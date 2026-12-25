package edu.itc.library.domain;

public sealed interface BorrowResult
        permits Borrowed, Rejected {
}