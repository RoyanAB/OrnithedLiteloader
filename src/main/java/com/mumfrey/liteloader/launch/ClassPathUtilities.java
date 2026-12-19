/*
 * This file is part of LiteLoader.
 * Copyright (C) 2012-16 Adam Mummery-Smith
 * All Rights Reserved.
 */
package com.mumfrey.liteloader.launch;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Stack;

import com.mumfrey.liteloader.launch.InjectionStrategy.InjectionPosition;
import com.mumfrey.liteloader.util.log.LiteLoaderLogger;

import net.minecraft.launchwrapper.LaunchClassLoader;

/**
 * Nasty horrible reflection hacks to do nasty things with the classpath
 * 
 * @author Adam Mummery-Smith
 */
public abstract class ClassPathUtilities
{
    /**
     * URLClassPath
     */
    private static Class<?> clURLClassPath;
    
    /**
     * URLClassLoader::ucp -> instance of URLClassPath
     */
    private static Field ucp;

    /**
     * URLClassPath::urls -> instance of Stack<URL> 
     */
    private static Field classPathURLs;

    /**
     * URLClassPath::path -> instance of ArrayList<URL> 
     */
    private static Field classPathPath;

    private static boolean canInject;

    static
    {
        try
        {
            ClassPathUtilities.clURLClassPath = Class.forName("sun.misc.URLClassPath");
            
            ClassPathUtilities.ucp = URLClassLoader.class.getDeclaredField("ucp");
            ClassPathUtilities.ucp.setAccessible(true);

            ClassPathUtilities.classPathURLs = ClassPathUtilities.clURLClassPath.getDeclaredField("urls");
            ClassPathUtilities.classPathURLs.setAccessible(true);
            ClassPathUtilities.classPathPath = ClassPathUtilities.clURLClassPath.getDeclaredField("path");
            ClassPathUtilities.classPathPath.setAccessible(true);
            ClassPathUtilities.canInject = true;
        }
        catch (Throwable th)
        {
            LiteLoaderLogger.severe(th, "ClassPathUtilities: Error initialising ClassPathUtilities, special class path injection disabled");
            th.printStackTrace();
        }
    }

    /**
     * Injects a URL into the classpath based on the specified injection
     * strategy.
     * 
     * @param classLoader
     * @param url
     */
    public static void injectIntoClassPath(URLClassLoader classLoader, URL url, InjectionStrategy strategy)
    {
        if (strategy == null || strategy.getPosition() == null)
        {
            ClassPathUtilities.addURL(classLoader, url);
            return;
        }

        if (strategy.getPosition() == InjectionPosition.Top)
        {
            ClassPathUtilities.injectIntoClassPath(classLoader, url);
        }
        else if (strategy.getPosition() == InjectionPosition.Base)
        {
            //port: LiteLoaderTweaker is disabled on Fabric
            //ClassPathUtilities.injectIntoClassPath(classLoader, url, LiteLoaderTweaker.getJarUrl());
            ClassPathUtilities.injectIntoClassPath(classLoader, url, (URL)null);
        }
        else if (strategy.getPosition() == InjectionPosition.Above)
        {
            String[] params = strategy.getParams();
            if (params.length > 0)
            {
                ClassPathUtilities.injectIntoClassPath(classLoader, url, params[0]);
            }
        }
        else
        {
            ClassPathUtilities.addURL(classLoader, url);
        }
    }

    /**
     * Injects a URL into the classpath at the TOP of the stack
     * 
     * @param classLoader
     * @param url
     */
    public static void injectIntoClassPath(URLClassLoader classLoader, URL url)
    {
        ClassPathUtilities.injectIntoClassPath(classLoader, url, (URL)null);
    }

    /**
     * Injects a URL into the classpath at the TOP of the stack
     * 
     * @param classLoader
     * @param url
     * @param above
     */
    @SuppressWarnings({ "unchecked" })
    public static void injectIntoClassPath(URLClassLoader classLoader, URL url, URL above)
    {
        if (ClassPathUtilities.canInject)
        {
            LiteLoaderLogger.info("ClassPathUtilities: attempting to inject %s into %s", url, classLoader.getClass().getSimpleName());

            try
            {
                Object classPath = ClassPathUtilities.ucp.get(classLoader);

                Stack<URL> urls = (Stack<URL>)ClassPathUtilities.classPathURLs.get(classPath);
                ArrayList<URL> path = (ArrayList<URL>)ClassPathUtilities.classPathPath.get(classPath);

                synchronized (urls)
                {
                    if (!path.contains(url))
                    {
                        urls.add(url);

                        if (above == null)
                        {
                            path.add(0, url);
                        }
                        else
                        {
                            for (int pos = path.size() - 1; pos > 0; pos--)
                            {
                                if (above.equals(path.get(pos)))
                                {
                                    path.add(pos, url);
                                }
                            }
                        }
                    }
                }
            }
            catch (Exception ex)
            {
                LiteLoaderLogger.warning("ClassPathUtilities: failed to inject %s", url);
            }
        }

        ClassPathUtilities.addURL(classLoader, url);
    }

    /**
     * @param classLoader
     * @param url
     * @param above
     */
    public static void injectIntoClassPath(URLClassLoader classLoader, URL url, String above)
    {
        above = above.trim().toLowerCase();
        if (above.length() < 1) return;

        for (URL classPathUrl : classLoader.getURLs())
        {
            if (classPathUrl.toString().toLowerCase().contains(above))
            {
                ClassPathUtilities.injectIntoClassPath(classLoader, url, classPathUrl);
                return;
            }
        }
    }

    /**
     * @param classLoader
     * @param url
     */
    public static void addURL(URLClassLoader classLoader, URL url)
    {
        if (classLoader instanceof LaunchClassLoader)
        {
            ((LaunchClassLoader)classLoader).addURL(url);
        }
        else
        {
            try
            {
                Method mAddUrl = URLClassLoader.class.getDeclaredMethod("addURL", URL.class);
                mAddUrl.setAccessible(true);
                mAddUrl.invoke(classLoader, url);
            }
            catch (Exception ex) {}
        }
    }

    /**
     * @param jarFile
     * @param classLoader
     */
    public static boolean isJarOnClassPath(File jarFile, URLClassLoader classLoader)
    {
        try
        {
            String jarURL = jarFile.toURI().toURL().toString();

            URL[] classPath = classLoader.getURLs();
            for (URL classPathEntry : classPath)
            {
                if (classPathEntry.toString().equals(jarURL))
                {
                    return true;
                }
            }
        }
        catch (Exception ex)
        {
            ex.printStackTrace();
        }

        return false;
    }

}
