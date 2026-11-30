/*
    SE 6362.001
    Course Project: Cyberminer Search Engine
    Team Members: Jonathan Loper (Leader), Kalani Kawaguchi, Zhi Li, Mitchell Vu
    File Name: ShiftedDescriptor.java
    Description: subclass of Descritor what addes a shift amount field and
                overides the getWord method to account for the shift amount
 */

package com.se6362.web;

public class ShiftedDescriptor extends Descriptor
{
    private int shiftAmount;

    public ShiftedDescriptor(Descriptor descriptor, int shiftAmount)
    {
        super(descriptor);
        this.shiftAmount = shiftAmount;
    }

    // returns the i-th word in the shifted text
    @Override
    public String getWord(int index)
    {
        return super.getWord((index + shiftAmount) % getLength());
    }

    // returns the shift amount
    public int getShiftAmount()
    {
        return shiftAmount;
    }
}
