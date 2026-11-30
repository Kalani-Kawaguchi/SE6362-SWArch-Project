/*
    SE 6362.001
    Course Project: Cyberminer Search Engine
    Team Members: Jonathan Loper (Leader), Kalani Kawaguchi, Zhi Li, Mitchell Vu
    File Name: KwicProcessingStep.java
    Description: Interface which all KWIC processing steps implement
 */

package com.se6362.index;

import com.se6362.web.*;

// returns the output of the processing step as a list of WebPage objects
public interface KwicProcessingStep
{
    PageList getOutput();
}
