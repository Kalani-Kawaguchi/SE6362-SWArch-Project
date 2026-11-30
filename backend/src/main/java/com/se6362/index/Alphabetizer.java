/*
    SE 6362.001
    Course Project: Cyberminer Search Engine
    Team Members: Jonathan Loper (Leader), Kalani Kawaguchi, Zhi Li, Mitchell Vu
    File Name: Alphabetizer.java
    Description: Module to alphabetize the descriptors of all pages in a PageList object
 */

package com.se6362.index;

import com.se6362.web.*;

public class Alphabetizer implements KwicProcessingStep
{
    private PageList inputPages;

    public Alphabetizer(PageList pages)
    {
        this.inputPages = pages;
    }

    // returns the PageList object containing all pages in alphabetical order
    @Override
    public PageList getOutput()
    {
        PageList outputPages = new PageList();
        outputPages.append(inputPages);
        outputPages.sortPages();

        // loop through and remove duplicates
        for (int i = 1; i < outputPages.getPageCount(); i++)
        {
            if (outputPages.getPage(i - 1).compareTo(outputPages.getPage(i)) == 0)
            {
                outputPages.deletePage(i); // because i is a duplicate
            }
        }
        return outputPages;
    }
}
