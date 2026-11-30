/*
    SE 6362.001
    Course Project: Cyberminer Search Engine
    Team Members: Jonathan Loper (Leader), Kalani Kawaguchi, Zhi Li, Mitchell Vu
    File Name: NotNode.java
    Description: Node in query tree that represents NOT operator
 */

package com.se6362.search;

public record NotNode(QueryNode operand) implements QueryNode
{
    // accepts a vistior object to process the data contained in this node and its
    // child
    @Override
    public String accept(QueryVisitor visitor)
    {
        return visitor.visitNot(this);
    }
}