package com.thevoxelbox.voxelsniper.util;

import java.util.regex.Pattern;

/**
 * Checks names of files that players can choose.
 */
public final class FileNames
{
    public static final String INVALID_NAME_MESSAGE = "Invalid file name. Use only letters, numbers, _ and - (at most 64), folders are separated by a single /.";
    private static final String SEGMENT = "[A-Za-z0-9_-]{1,64}";
    private static final Pattern VALID_NAME = Pattern.compile(SEGMENT + "(/" + SEGMENT + ")*");

    private FileNames()
    {
    }

    /**
     * @param name file name without extension, folders separated by a single slash
     * @return true if the name can not leave the folder of the plugin
     */
    public static boolean isValid(final String name)
    {
        return name != null && VALID_NAME.matcher(name).matches();
    }
}
