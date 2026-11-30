/*
    SE 6362.001
    Course Project: Cyberminer Search Engine
    Team Members: Jonathan Loper (Leader), Kalani Kawaguchi, Zhi Li, Mitchell Vu
    File Name: PageList.java
    Description: module for storing the text of a webpage descriptor and retrieving it word-by-word
 */

package com.se6362.web;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Collections;
import java.util.StringJoiner;

import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;

public class PageList implements Iterable<WebPage>
{
    private ArrayList<WebPage> pages = new ArrayList<>();

    @Override
    public Iterator<WebPage> iterator()
    {
        // Delegate directly to ArrayList's built-in iterator
        return pages.iterator();
    }

    // appends one webpage to the page list
    public void append(WebPage page)
    {
        pages.add(page);
    }

    // appends multiple webpages to the list
    public void append(PageList pages)
    {
        for (WebPage page : pages)
        {
            append(page);
        }
    }

    // returns the i-th webpage in the list
    public WebPage getPage(int index)
    {
        return pages.get(index);
    }

    // returns the number of pages in the list
    public int getPageCount()
    {
        return pages.size();
    }

    // removes all webpages from the list
    public void clear()
    {
        pages.clear();
    }

    // sort pages alphabetically
    public void sortPages()
    {
        Collections.sort(pages);
    }

    // delete the i-th page
    public void deletePage(int index)
    {
        pages.remove(index);
    }

    // returns a string containing all the descriptors of each webpage on seperate
    // lines (mostly for testing)
    public String toString()
    {
        StringJoiner stringJoiner = new StringJoiner("\n");
        for (WebPage webPage : pages)
        {
            stringJoiner.add(webPage.getDescriptor().toString());
        }
        return stringJoiner.toString();
    }

    // returns an array of Json nodes where each node represents a webpage
    public ArrayNode toJsonArray()
    {
        ArrayNode jsonArray = JsonNodeFactory.instance.arrayNode();

        for (WebPage page : pages)
        {
            jsonArray.add(page.toJsonNode());
        }

        return jsonArray;
    }
}
