package com.silentsignals.model;

/**
 * Speakable defines the contract for any communication item that can be
 * spoken aloud or summarized for the user.
 *
 * OOPS Concept: ABSTRACTION (via Interface).
 */
public interface Speakable {

    /**
     * Returns the natural spoken text for Text-to-Speech output.
     */
    String getSpokenText();

    /**
     * Returns a short human-readable summary of this item.
     */
    String getDisplaySummary();
}
