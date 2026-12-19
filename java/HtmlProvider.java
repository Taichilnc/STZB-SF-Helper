package com.stzbmumu.helper;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.List;

/* loaded from: classes.dex */
public class HtmlProvider extends ContentProvider {
    public static final String AUTHORITY = "com.stzbmumu.helper.html";

    @Override // android.content.ContentProvider
    public int delete(Uri uri, String str, String[] strArr) {
        return 0;
    }

    @Override // android.content.ContentProvider
    public Uri insert(Uri uri, ContentValues contentValues) {
        return null;
    }

    @Override // android.content.ContentProvider
    public boolean onCreate() {
        return true;
    }

    @Override // android.content.ContentProvider
    public Cursor query(Uri uri, String[] strArr, String str, String[] strArr2, String str2) {
        return null;
    }

    @Override // android.content.ContentProvider
    public int update(Uri uri, ContentValues contentValues, String str, String[] strArr) {
        return 0;
    }

    @Override // android.content.ContentProvider
    public ParcelFileDescriptor openFile(Uri uri, String str) throws FileNotFoundException {
        File resolve = resolve(uri);
        if (resolve == null || !resolve.exists() || !resolve.isFile()) {
            throw new FileNotFoundException(uri.toString());
        }
        return ParcelFileDescriptor.open(resolve, 268435456);
    }

    private static File resolve(Uri uri) {
        List<String> pathSegments;
        String str = Store.DIR;
        if (str == null || str.length() == 0 || (pathSegments = uri.getPathSegments()) == null || pathSegments.isEmpty()) {
            return null;
        }
        File file = new File(str);
        String rootDir = Zone.rootDir();
        File file2 = (rootDir == null || rootDir.length() == 0) ? null : new File(rootDir);
        StringBuilder sb = new StringBuilder();
        for (String str2 : pathSegments) {
            if (str2 != null && str2.length() != 0 && !"..".equals(str2)) {
                if (sb.length() > 0) {
                    sb.append(File.separatorChar);
                }
                sb.append(str2);
            }
        }
        if (sb.length() == 0) {
            return null;
        }
        if (file2 != null) {
            File file3 = new File(file2, sb.toString());
            if (file3.exists()) {
                return file3;
            }
        }
        File file4 = new File(file, sb.toString());
        file4.exists();
        return file4;
    }

    @Override // android.content.ContentProvider
    public String getType(Uri uri) {
        String lastPathSegment = uri.getLastPathSegment();
        return (lastPathSegment == null || !lastPathSegment.toLowerCase().endsWith(".html")) ? (lastPathSegment == null || !lastPathSegment.toLowerCase().endsWith(".json")) ? (lastPathSegment == null || !lastPathSegment.toLowerCase().endsWith(".txt")) ? "application/octet-stream" : "text/plain" : "application/json" : "text/html";
    }
}
