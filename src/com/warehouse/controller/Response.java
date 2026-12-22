package com.warehouse.controller;

/**
 * The answer of the controller. It only carries data; showing it to the user is the job of the view.
 *
 * @param text the text to show to the user
 * @param ok   {@code false} if the request could not be carried out
 * @param exit {@code true} if the application should stop after showing this response
 */
public record Response(String text, boolean ok, boolean exit) {

    /**
     * @param text the result to show
     * @return a successful response
     */
    public static Response success(String text) {
        return new Response(text, true, false);
    }

    /**
     * @param text the error message to show
     * @return a failed response; the application keeps running
     */
    public static Response failure(String text) {
        return new Response(text, false, false);
    }

    /**
     * @param text the farewell message to show
     * @return a successful response that asks the application to stop
     */
    public static Response goodbye(String text) {
        return new Response(text, true, true);
    }
}
