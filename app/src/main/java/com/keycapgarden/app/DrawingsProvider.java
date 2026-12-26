package com.keycapgarden.app;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.File;
import java.io.FileNotFoundException;

public class DrawingsProvider extends ContentProvider {
    @Override public boolean onCreate(){return true;}
    private File resolve(Uri uri) throws FileNotFoundException {
        String name=uri.getLastPathSegment();
        if(name==null || !name.matches("drawing_[0-9]+\\.png")) throw new FileNotFoundException("Invalid drawing");
        File dir=new File(getContext().getFilesDir(),"drawings");
        File file=new File(dir,name);
        try { if(!file.getCanonicalPath().startsWith(dir.getCanonicalPath()+File.separator)) throw new FileNotFoundException("Invalid path"); }
        catch(java.io.IOException e){throw new FileNotFoundException("Invalid path");}
        if(!file.isFile()) throw new FileNotFoundException("Drawing not found");
        return file;
    }
    @Override public String getType(Uri uri){return "image/png";}
    @Override public ParcelFileDescriptor openFile(Uri uri,String mode) throws FileNotFoundException {
        if(!"r".equals(mode)) throw new FileNotFoundException("Read only");
        return ParcelFileDescriptor.open(resolve(uri),ParcelFileDescriptor.MODE_READ_ONLY);
    }
    @Override public Cursor query(Uri uri,String[] projection,String selection,String[] selectionArgs,String sortOrder) {
        try {
            File f=resolve(uri);
            MatrixCursor c=new MatrixCursor(new String[]{"_display_name","_size"});
            c.addRow(new Object[]{f.getName(),f.length()});
            return c;
        } catch(Exception e){return null;}
    }
    @Override public Uri insert(Uri uri,ContentValues values){throw new UnsupportedOperationException();}
    @Override public int delete(Uri uri,String selection,String[] selectionArgs){throw new UnsupportedOperationException();}
    @Override public int update(Uri uri,ContentValues values,String selection,String[] selectionArgs){throw new UnsupportedOperationException();}
}