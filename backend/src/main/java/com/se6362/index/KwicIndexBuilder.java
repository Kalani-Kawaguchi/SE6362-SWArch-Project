/*
    SE 6362.001
    Course Project: Cyberminer Search Engine
    Team Members: Jonathan Loper (Leader), Kalani Kawaguchi, Zhi Li, Mitchell Vu
    File Name: KwicIndexBuilder.java
    Description: Accepts an input stream containing a set of filter characters and a list of webpages
                and builds a KWIC index over the given webpages,
                filtering out all symbols that are in the set of filter characters.
 */

package com.se6362.index;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;

import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.Set;
import java.util.HashSet;

import com.se6362.web.*;

public class KwicIndexBuilder
{
    private static final int BATCH_SIZE = 10;

    private PageList inputWebpages = new PageList();
    private PageList KwicIndex = new PageList();
    private Set<Character> filteredSymbols = new HashSet<>();
    private boolean filteredSymbolsConfigured = false;

    // returns all KWIC index entries as a list of WebPage objects
    public PageList getKwicIndex()
    {
        return KwicIndex;
    }

    // returns the original webpage data retrived from the input stream
    public PageList getInputWebpages()
    {
        return inputWebpages;
    }

    // Runs the KWIC indexing using incremental processing.
    public void buildIndex(InputStream inputStream) throws IOException
    {
        filteredSymbolsConfigured = false;

        // create a parser to read the JSON file
        try (JsonParser parser = new JsonFactory().createParser(inputStream))
        {
            if (parser.nextToken() != JsonToken.START_OBJECT)
            {
                throw new IOException("Expected a JSON object.");
            }

            boolean webpageDataFound = false;

            // A correctly formated JSON file will contain two objects a the root level
            // One is filteredSymbols, which contains a list of characters that should be
            // filtered from input.
            // The other is webpageData, which contains the data that we want to build an
            // index over
            while (parser.nextToken() != JsonToken.END_OBJECT)
            {
                JsonToken token = parser.nextToken();

                if (parser.currentName().equals("filteredSymbols") && !filteredSymbolsConfigured)
                {
                    readFilteredSymbols(parser, token);
                }
                else if (parser.currentName().equals("webpageData"))
                {
                    if (token != JsonToken.START_ARRAY)
                    {
                        throw new IOException("webpageData must be a JSON array.");
                    }
                    if (!filteredSymbolsConfigured)
                    {
                        setDefaultFilteredSymbols();
                    }
                    processWebData(parser);
                    webpageDataFound = true;
                    break;
                }
                else
                {
                    parser.skipChildren();
                }
            }

            if (!webpageDataFound)
            {
                throw new IOException("Missing webpageData in JSON request.");
            }
        }
    }

    // reads and records filter symbols from input stream
    private void readFilteredSymbols(JsonParser parser, JsonToken token) throws IOException
    {
        filteredSymbols.clear();
        filteredSymbolsConfigured = true;

        if (token == JsonToken.VALUE_NULL)
        {
            return;
        }

        if (token != JsonToken.START_ARRAY)
        {
            throw new IOException("filteredSymbols must be a JSON array.");
        }

        while (parser.nextToken() != JsonToken.END_ARRAY)
        {
            if (parser.currentToken() != JsonToken.VALUE_STRING)
            {
                throw new IOException("Filtered symbols must be strings.");
            }

            String symbol = parser.getText();

            if (symbol.length() != 1)
            {
                throw new IOException(
                        "Each filtered symbol must contain exactly one character.");
            }

            filteredSymbols.add(symbol.charAt(0));
        }
    }

    // Adds all Unicode punctuation and special symbol characters to the filter.
    // This operation is performed only when no filter characters are provided
    private void setDefaultFilteredSymbols()
    {
        filteredSymbols.clear();

        for (int i = 0; i <= Character.MAX_VALUE; i++)
        {
            char character = (char) i;
            int type = Character.getType(character);

            if (type == Character.CONNECTOR_PUNCTUATION ||
                    type == Character.DASH_PUNCTUATION ||
                    type == Character.START_PUNCTUATION ||
                    type == Character.END_PUNCTUATION ||
                    type == Character.INITIAL_QUOTE_PUNCTUATION ||
                    type == Character.FINAL_QUOTE_PUNCTUATION ||
                    type == Character.OTHER_PUNCTUATION ||
                    type == Character.MATH_SYMBOL ||
                    type == Character.CURRENCY_SYMBOL ||
                    type == Character.MODIFIER_SYMBOL ||
                    type == Character.OTHER_SYMBOL)
            {
                filteredSymbols.add(character);
            }
        }

    }

    // runs concurrent processing of the web data portion of the input stream.
    private void processWebData(JsonParser parser) throws IOException
    {
        int consumerThreadCount = Runtime.getRuntime().availableProcessors();

        ExecutorService executor = Executors.newFixedThreadPool(consumerThreadCount);

        try (InputBuffer inputBuffer = new InputBuffer(parser, consumerThreadCount))
        {
            for (int i = 0; i < consumerThreadCount; i++)
            {
                final int workerId = i;

                executor.submit(() ->
                {
                    int count = 1;

                    try
                    {
                        while (true)
                        {
                            PageList input = inputBuffer.getNextBatch(BATCH_SIZE);

                            if (input.getPageCount() == 0)
                            {
                                break;
                            }

                            this.processBatch(input);

                            System.out.println(
                                    "Worker " + workerId + " processed batch " + count + ".");

                            count++;

                            if (input.getPageCount() < BATCH_SIZE)
                            {
                                break;
                            }
                        }
                    }
                    catch (Exception e)
                    {
                        System.err.println(
                                "Worker " + workerId + " crashed: " + e.getMessage());
                    }
                });
            }

            executor.shutdown();
            executor.awaitTermination(1, TimeUnit.HOURS);
        }
        catch (InterruptedException e)
        {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
            throw new IOException("Index processing was interrupted.", e);
        }
    }

    // processes a batch of webpages recieved as input from the input buffer by
    // running them through all the KWIC processing steps
    private void processBatch(PageList inputPages)
    {
        updateInput(inputPages);

        KwicProcessingStep symbolFilter = new SymbolFilter(inputPages, filteredSymbols);

        PageList filteredPages = symbolFilter.getOutput();

        KwicProcessingStep circularShift = new CircularShifter(filteredPages);

        PageList shiftedPages = circularShift.getOutput();

        KwicProcessingStep noiseWorkRemover = new NoiseWordRemover(shiftedPages);

        PageList noiseWordlessPages = noiseWorkRemover.getOutput();

        KwicProcessingStep alphabetizer = new Alphabetizer(noiseWordlessPages);

        PageList alphabetizedPages = alphabetizer.getOutput();

        updateOutput(alphabetizedPages);
    }

    // thread safe method to update the current KWIC index with new pages
    private synchronized void updateOutput(PageList newOutput)
    {
        KwicProcessingStep merger = new Merger(KwicIndex, newOutput);
        this.KwicIndex = merger.getOutput();
    }

    // thread safe method to update the current list of webpages with new input from
    // the input buffer
    private synchronized void updateInput(PageList newInput)
    {
        inputWebpages.append(newInput);
    }
}