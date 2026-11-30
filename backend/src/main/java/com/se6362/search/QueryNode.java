/*
    SE 6362.001
    Course Project: Cyberminer Search Engine
    Team Members: Jonathan Loper (Leader), Kalani Kawaguchi, Zhi Li, Mitchell Vu
    File Name: QueryNode.java
    Description: Inteface for a node of query tree
 */

package com.se6362.search;

public interface QueryNode
{
    String accept(QueryVisitor visitor);
}