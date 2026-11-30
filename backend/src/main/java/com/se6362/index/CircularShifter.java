/*
    SE 6362.001
    Course Project: Cyberminer Search Engine
    Team Members: Jonathan Loper (Leader), Kalani Kawaguchi, Zhi Li, Mitchell Vu
    File Name: CircularShifter.java
    Description: Module to generate all circular shifts of a webpage descriptor's text
 */

package com.se6362.index;

import com.se6362.web.*;

public class CircularShifter implements KwicProcessingStep
{
    private PageList inputPages;

    public CircularShifter(PageList pages)
    {
        this.inputPages = pages;
    }

    // returns a PageList object containing all circular shifts of the Input
    // PageList object
    @Override
    public PageList getOutput()
    {
        PageList outputPages = new PageList();
        for (WebPage page : inputPages)
        {
            PageList shifts = new PageList();
            for (int i = 0; i < page.getDescriptor().getLength(); i++)
            {
                shifts.append(
                        new WebPage(page.getTitle(), page.getUrl(), new ShiftedDescriptor(page.getDescriptor(), i)));
            }
            outputPages.append(shifts);
        }
        return outputPages;
    }
}
