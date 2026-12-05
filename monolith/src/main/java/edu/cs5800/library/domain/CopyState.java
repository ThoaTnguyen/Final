package edu.cs5800.library.domain;

/**
 * State: each concrete state allows a different subset of shelf transitions.
 */
public interface CopyState {

    CopyStatus status();

    void checkout(Copy copy, String patronId);

    void returnCopy(Copy copy);

    void reserveFor(Copy copy, String patronId);
}
