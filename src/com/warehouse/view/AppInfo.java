package com.warehouse.view;

/**
 * The information shown in the banner when the application starts.
 *
 * @param name           application name
 * @param version        application version
 * @param createdOn      creation date
 * @param developerName  name of the developer
 * @param developerEmail email address of the developer
 * @param developerPhone phone number of the developer
 */
public record AppInfo(String name, String version, String createdOn,
                      String developerName, String developerEmail, String developerPhone) {

    /** Used when the real information is not available, e.g. when the start-up failed. */
    public static final AppInfo UNKNOWN = new AppInfo("Warehouse Search System", "?", "?", "?", "?", "?");
}
