/*
    SE 6362.001
    Course Project: Cyberminer Search Engine
    Team Members: Jonathan Loper (Leader), Kalani Kawaguchi, Zhi Li, Mitchell Vu
    File Name: BinaryNode.java
    Description: Node in query tree that represents an AND or OR operator
 */

package com.se6362.search;

public record BinaryNode(String operator, QueryNode left, QueryNode right) implements QueryNode
{
    // accepts a vistior object to process the data contained in this node and its
    // children
    @Override
    public String accept(QueryVisitor visitor)
    {
        return visitor.visitBinary(this);
    }
}