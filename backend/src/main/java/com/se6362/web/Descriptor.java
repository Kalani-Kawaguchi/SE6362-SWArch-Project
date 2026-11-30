/*
    SE 6362.001
    Course Project: Cyberminer Search Engine
    Team Members: Jonathan Loper (Leader), Kalani Kawaguchi, Zhi Li, Mitchell Vu
    File Name: Descriptor.java
    Description: module for storing the text of a webpage descriptor and retrieving it word-by-word
 */

package com.se6362.web;

import java.util.StringJoiner;

public class Descriptor
{
    private String[] words;

    public Descriptor(String text)
    {
        words = text.split("\\p{javaWhitespace}+");
    }

    public Descriptor(Descriptor other)
    {
        words = other.words;
    }

    // returns the i-th word in the descriptor string
    public String getWord(int index)
    {
        return words[index];
    }

    // returns a string containing all words in a descriptor
    public String toString()
    {
        StringJoiner stringJoiner = new StringJoiner(" ");
        for (int i = 0; i < words.length; i++)
        {
            stringJoiner.add(getWord(i));
        }
        return stringJoiner.toString();
    }

    // retunrs the length of the descriptor in terms of number of words
    public int getLength()
    {
        return words.length;
    }

}
