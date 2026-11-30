/*
    SE 6362.001
    Course Project: Cyberminer Search Engine
    Team Members: Jonathan Loper (Leader), Kalani Kawaguchi, Zhi Li, Mitchell Vu
    File Name: QueryVisitor.java
    Description: Interface for implementation of visitor pattern over query tree
 */

package com.se6362.search;

public class RankByAccessFrequency implements PageRankStrategy
{
    @Override
    public String generateOrderBy()
    {
        return " ORDER BY sponsorship_level DESC, access_frequency DESC;";
    }
}