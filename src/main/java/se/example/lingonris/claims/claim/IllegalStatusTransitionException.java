package se.example.lingonris.claims.claim;

import se.example.lingonris.claims.common.ConflictException;

class IllegalStatusTransitionException extends ConflictException {

    IllegalStatusTransitionException(ClaimStatus from, ClaimStatus to) {
        super("A claim in status " + from + " cannot change to " + to);
    }

}