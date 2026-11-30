/*
    SE 6362.001
    Course Project: Cyberminer Search Engine
    Team Members: Jonathan Loper (Leader), Kalani Kawaguchi, Zhi Li, Mitchell Vu
    File Name: SymbolFilter.java
    Description: KWIC processing step to filter out meaningless symbols from the descriptors of webpages
 */

package com.se6362.index;

import com.se6362.web.*;
import java.util.Set;

public class SymbolFilter implements KwicProcessingStep
{
    private Set<Character> filteredSymbols;
    PageList inputPages;

    public SymbolFilter(PageList inputPages, Set<Character> filteredSymbols)
    {
        this.filteredSymbols = Set.copyOf(filteredSymbols);
        this.inputPages = inputPages;
    }

    // returns the list of webpages were all symbols that mache a filteredSymbol
    // have been removed
    @Override
    public PageList getOutput()
    {
        PageList outputPages = new PageList();
        for (int i = 0; i < inputPages.getPageCount(); i++)
        {
            WebPage current = inputPages.getPage(i);
            outputPages.append(
                    new WebPage(current.getTitle(), current.getUrl(), this.filter(current.getDescriptor().toString())));
        }
        return outputPages;
    }

    // removes all filtered symbols from the String text and returns the result
    public String filter(String text)
    {
        if (text == null)
        {
            return null;
        }

        StringBuilder result = new StringBuilder();

        for (char character : text.toCharArray())
        {
            if (!filteredSymbols.contains(character))
            {
                result.append(character);
            }
        }

        return result.toString();
    }
}
