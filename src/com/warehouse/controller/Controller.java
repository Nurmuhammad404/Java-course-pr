package com.warehouse.controller;

/**
 * Entry point of the controller layer. Receives requests from the view, finds out what the user
 * wants, calls the service layer and returns the result.
 */
public interface Controller {

    /**
     * Carries out a request. This method never throws: every problem is reported
     * as a failed {@link Response}.
     *
     * @param request the request to carry out, not null
     * @return the response to show to the user
     */
    Response execute(Request request);
}
