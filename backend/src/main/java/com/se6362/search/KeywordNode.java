/*
    SE 6362.001
    Course Project: Cyberminer Search Engine
    Team Members: Jonathan Loper (Leader), Kalani Kawaguchi, Zhi Li, Mitchell Vu
    File Name: KeywordNode.java
    Description: Node in query tree that represents a keyword
 */

package com.se6362.search;

public record KeywordNode(String keyword) implements QueryNode
{
    // accepts a vistior object to process the data contained in this node
    @Override
    public String accept(QueryVisitor visitor)
    {
        return visitor.visitKeyword(this);
    }
}