/*
    SE 6362.001
    Course Project: Cyberminer Search Engine
    Team Members: Jonathan Loper (Leader), Kalani Kawaguchi, Zhi Li, Mitchell Vu
    File Name: RankByTitle.java
    Description: Strategy for ranking search results alphabetically by their titles
 */

package com.se6362.search;

public class RankByTitle implements PageRankStrategy
{
    @Override
    public String generateOrderBy()
    {
        return " ORDER BY sponsorship_level DESC, title ASC;";
    }
}