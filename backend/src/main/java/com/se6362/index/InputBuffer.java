/*
    SE 6362.001
    Course Project: Cyberminer Search Engine
    Team Members: Jonathan Loper (Leader), Kalani Kawaguchi, Zhi Li, Mitchell Vu
    File Name: InputBuffer.java
    Description: Module to read Json file containing web data and store data in tempoary buffer
 */

package com.se6362.index;

import java.io.IOException;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import com.fasterxml.jackson.core.JsonParser;

import com.se6362.web.*;

public class InputBuffer implements AutoCloseable
{
    private final BlockingQueue<WebPage> buffer = new LinkedBlockingQueue<>(1000);

    private static final WebPage END_OF_FILE = new WebPage("", "", "END_OF_FILE");

    private final Thread readerThread;
    private volatile IOException readException = null;

    // Upon instantiation, an InputBuffer object imediatelly beings reading the file
    // incrementally
    // and pushing data to the buffer.
    public InputBuffer(JsonParser parser, int consumerCount) throws IOException
    {
        // reading the web data is done on a seperate thread from the rest of the
        // application
        readerThread = new Thread(() ->
        {
            try
            {
                JsonReader reader = new JsonReader(parser);
                while (reader.hasNext())
                {
                    buffer.put(reader.readNext());
                }
            }
            catch (IOException e)
            {
                readException = e;
            }
            catch (InterruptedException e)
            {
                Thread.currentThread().interrupt();
                return;
            }
            finally
            {
                // One poison pill for each consumer.
                for (int i = 0; i < consumerCount; i++)
                {
                    try
                    {
                        buffer.put(END_OF_FILE);
                    }
                    catch (InterruptedException e)
                    {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        });

        readerThread.start();
    }

    // returns a batch of data extracted from the buffer
    public PageList getNextBatch(int batchSize) throws IOException
    {
        PageList pages = new PageList();

        try
        {
            for (int i = 0; i < batchSize; i++)
            {
                WebPage next = buffer.take();

                if (next == END_OF_FILE)
                {
                    if (readException != null)
                    {
                        throw readException;
                    }

                    break;
                }

                pages.append(next);
            }
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
            throw new IOException("Input processing interrupted.", e);
        }

        return pages;
    }

    // closes the buffer so that the reader thread halts
    @Override
    public void close() throws IOException
    {
        readerThread.interrupt();

        try
        {
            readerThread.join();
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted while closing InputBuffer.", e);
        }
    }
}