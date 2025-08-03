package com.google.android.exoplayer2.upstream.cache;

import android.util.SparseArray;
import com.google.android.exoplayer2.upstream.cache.Cache;
import com.google.android.exoplayer2.util.Assertions;
import com.google.android.exoplayer2.util.AtomicFile;
import com.google.android.exoplayer2.util.ReusableBufferedOutputStream;
import com.google.android.exoplayer2.util.Util;
import java.io.Closeable;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Random;
import java.util.Set;
import javax.crypto.Cipher;
import javax.crypto.CipherOutputStream;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/* loaded from: classes.dex */
class CachedContentIndex {
    public static final String FILE_NAME = "cached_content_index.exi";
    private static final int FLAG_ENCRYPTED_INDEX = 1;
    private static final String TAG = "CachedContentIndex";
    private static final int VERSION = 1;
    private final AtomicFile atomicFile;
    private ReusableBufferedOutputStream bufferedOutputStream;
    private boolean changed;
    private final Cipher cipher;
    private final boolean encrypt;
    private final SparseArray<String> idToKey;
    private final HashMap<String, CachedContent> keyToContent;
    private final SecretKeySpec secretKeySpec;

    public CachedContentIndex(File file) {
        this(file, null);
    }

    public CachedContentIndex(File file, byte[] bArr) {
        this(file, bArr, bArr != null);
    }

    public CachedContentIndex(File file, byte[] bArr, boolean z) {
        this.encrypt = z;
        if (bArr != null) {
            Assertions.checkArgument(bArr.length == 16);
            try {
                this.cipher = getCipher();
                this.secretKeySpec = new SecretKeySpec(bArr, "AES");
            } catch (NoSuchAlgorithmException | NoSuchPaddingException e) {
                throw new IllegalStateException(e);
            }
        } else {
            Assertions.checkState(!z);
            this.cipher = null;
            this.secretKeySpec = null;
        }
        this.keyToContent = new HashMap<>();
        this.idToKey = new SparseArray<>();
        this.atomicFile = new AtomicFile(new File(file, FILE_NAME));
    }

    public void load() {
        Assertions.checkState(!this.changed);
        if (readFile()) {
            return;
        }
        this.atomicFile.delete();
        this.keyToContent.clear();
        this.idToKey.clear();
    }

    public void store() throws Throwable {
        if (this.changed) {
            writeFile();
            this.changed = false;
        }
    }

    public CachedContent add(String str) {
        CachedContent cachedContent = this.keyToContent.get(str);
        return cachedContent == null ? addNew(str, -1L) : cachedContent;
    }

    public CachedContent get(String str) {
        return this.keyToContent.get(str);
    }

    public Collection<CachedContent> getAll() {
        return this.keyToContent.values();
    }

    public int assignIdForKey(String str) {
        return add(str).id;
    }

    public String getKeyForId(int i) {
        return this.idToKey.get(i);
    }

    public void removeEmpty(String str) {
        CachedContent cachedContentRemove = this.keyToContent.remove(str);
        if (cachedContentRemove != null) {
            Assertions.checkState(cachedContentRemove.isEmpty());
            this.idToKey.remove(cachedContentRemove.id);
            this.changed = true;
        }
    }

    public void removeEmpty() {
        ArrayList arrayList = new ArrayList();
        for (CachedContent cachedContent : this.keyToContent.values()) {
            if (cachedContent.isEmpty()) {
                arrayList.add(cachedContent.key);
            }
        }
        for (int i = 0; i < arrayList.size(); i++) {
            removeEmpty((String) arrayList.get(i));
        }
    }

    public Set<String> getKeys() {
        return this.keyToContent.keySet();
    }

    public void setContentLength(String str, long j) {
        CachedContent cachedContent = get(str);
        if (cachedContent == null) {
            addNew(str, j);
        } else if (cachedContent.getLength() != j) {
            cachedContent.setLength(j);
            this.changed = true;
        }
    }

    public long getContentLength(String str) {
        CachedContent cachedContent = get(str);
        if (cachedContent == null) {
            return -1L;
        }
        return cachedContent.getLength();
    }

    /* JADX WARN: Removed duplicated region for block: B:47:0x0099  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private boolean readFile() throws java.lang.Throwable {
        /*
            r8 = this;
            r0 = 0
            r1 = 0
            java.io.BufferedInputStream r2 = new java.io.BufferedInputStream     // Catch: java.lang.Throwable -> L83 java.io.IOException -> L86 java.io.FileNotFoundException -> L9d
            com.google.android.exoplayer2.util.AtomicFile r3 = r8.atomicFile     // Catch: java.lang.Throwable -> L83 java.io.IOException -> L86 java.io.FileNotFoundException -> L9d
            java.io.InputStream r3 = r3.openRead()     // Catch: java.lang.Throwable -> L83 java.io.IOException -> L86 java.io.FileNotFoundException -> L9d
            r2.<init>(r3)     // Catch: java.lang.Throwable -> L83 java.io.IOException -> L86 java.io.FileNotFoundException -> L9d
            java.io.DataInputStream r3 = new java.io.DataInputStream     // Catch: java.lang.Throwable -> L83 java.io.IOException -> L86 java.io.FileNotFoundException -> L9d
            r3.<init>(r2)     // Catch: java.lang.Throwable -> L83 java.io.IOException -> L86 java.io.FileNotFoundException -> L9d
            int r1 = r3.readInt()     // Catch: java.io.IOException -> L81 java.lang.Throwable -> L96 java.io.FileNotFoundException -> L9e
            r4 = 1
            if (r1 == r4) goto L1d
            com.google.android.exoplayer2.util.Util.closeQuietly(r3)
            return r0
        L1d:
            int r1 = r3.readInt()     // Catch: java.io.IOException -> L81 java.lang.Throwable -> L96 java.io.FileNotFoundException -> L9e
            r1 = r1 & r4
            if (r1 == 0) goto L54
            javax.crypto.Cipher r1 = r8.cipher     // Catch: java.io.IOException -> L81 java.lang.Throwable -> L96 java.io.FileNotFoundException -> L9e
            if (r1 != 0) goto L2c
            com.google.android.exoplayer2.util.Util.closeQuietly(r3)
            return r0
        L2c:
            r1 = 16
            byte[] r1 = new byte[r1]     // Catch: java.io.IOException -> L81 java.lang.Throwable -> L96 java.io.FileNotFoundException -> L9e
            r3.readFully(r1)     // Catch: java.io.IOException -> L81 java.lang.Throwable -> L96 java.io.FileNotFoundException -> L9e
            javax.crypto.spec.IvParameterSpec r5 = new javax.crypto.spec.IvParameterSpec     // Catch: java.io.IOException -> L81 java.lang.Throwable -> L96 java.io.FileNotFoundException -> L9e
            r5.<init>(r1)     // Catch: java.io.IOException -> L81 java.lang.Throwable -> L96 java.io.FileNotFoundException -> L9e
            javax.crypto.Cipher r1 = r8.cipher     // Catch: java.lang.Throwable -> L4d java.io.IOException -> L81 java.lang.Throwable -> L96 java.io.FileNotFoundException -> L9e
            r6 = 2
            javax.crypto.spec.SecretKeySpec r7 = r8.secretKeySpec     // Catch: java.lang.Throwable -> L4d java.io.IOException -> L81 java.lang.Throwable -> L96 java.io.FileNotFoundException -> L9e
            r1.init(r6, r7, r5)     // Catch: java.lang.Throwable -> L4d java.io.IOException -> L81 java.lang.Throwable -> L96 java.io.FileNotFoundException -> L9e
            java.io.DataInputStream r1 = new java.io.DataInputStream     // Catch: java.io.IOException -> L81 java.lang.Throwable -> L96 java.io.FileNotFoundException -> L9e
            javax.crypto.CipherInputStream r5 = new javax.crypto.CipherInputStream     // Catch: java.io.IOException -> L81 java.lang.Throwable -> L96 java.io.FileNotFoundException -> L9e
            javax.crypto.Cipher r6 = r8.cipher     // Catch: java.io.IOException -> L81 java.lang.Throwable -> L96 java.io.FileNotFoundException -> L9e
            r5.<init>(r2, r6)     // Catch: java.io.IOException -> L81 java.lang.Throwable -> L96 java.io.FileNotFoundException -> L9e
            r1.<init>(r5)     // Catch: java.io.IOException -> L81 java.lang.Throwable -> L96 java.io.FileNotFoundException -> L9e
            goto L5b
        L4d:
            r1 = move-exception
            java.lang.IllegalStateException r2 = new java.lang.IllegalStateException     // Catch: java.io.IOException -> L81 java.lang.Throwable -> L96 java.io.FileNotFoundException -> L9e
            r2.<init>(r1)     // Catch: java.io.IOException -> L81 java.lang.Throwable -> L96 java.io.FileNotFoundException -> L9e
            throw r2     // Catch: java.io.IOException -> L81 java.lang.Throwable -> L96 java.io.FileNotFoundException -> L9e
        L54:
            boolean r1 = r8.encrypt     // Catch: java.io.IOException -> L81 java.lang.Throwable -> L96 java.io.FileNotFoundException -> L9e
            if (r1 == 0) goto L5a
            r8.changed = r4     // Catch: java.io.IOException -> L81 java.lang.Throwable -> L96 java.io.FileNotFoundException -> L9e
        L5a:
            r1 = r3
        L5b:
            int r2 = r1.readInt()     // Catch: java.lang.Throwable -> L83 java.io.IOException -> L86 java.io.FileNotFoundException -> L9d
            r3 = 0
            r5 = 0
        L61:
            if (r3 >= r2) goto L73
            com.google.android.exoplayer2.upstream.cache.CachedContent r6 = new com.google.android.exoplayer2.upstream.cache.CachedContent     // Catch: java.lang.Throwable -> L83 java.io.IOException -> L86 java.io.FileNotFoundException -> L9d
            r6.<init>(r1)     // Catch: java.lang.Throwable -> L83 java.io.IOException -> L86 java.io.FileNotFoundException -> L9d
            r8.add(r6)     // Catch: java.lang.Throwable -> L83 java.io.IOException -> L86 java.io.FileNotFoundException -> L9d
            int r6 = r6.headerHashCode()     // Catch: java.lang.Throwable -> L83 java.io.IOException -> L86 java.io.FileNotFoundException -> L9d
            int r5 = r5 + r6
            int r3 = r3 + 1
            goto L61
        L73:
            int r2 = r1.readInt()     // Catch: java.lang.Throwable -> L83 java.io.IOException -> L86 java.io.FileNotFoundException -> L9d
            if (r2 == r5) goto L7d
            com.google.android.exoplayer2.util.Util.closeQuietly(r1)
            return r0
        L7d:
            com.google.android.exoplayer2.util.Util.closeQuietly(r1)
            return r4
        L81:
            r1 = move-exception
            goto L89
        L83:
            r0 = move-exception
            r3 = r1
            goto L97
        L86:
            r2 = move-exception
            r3 = r1
            r1 = r2
        L89:
            java.lang.String r2 = "CachedContentIndex"
            java.lang.String r4 = "Error reading cache content index file."
            android.util.Log.e(r2, r4, r1)     // Catch: java.lang.Throwable -> L96
            if (r3 == 0) goto L95
            com.google.android.exoplayer2.util.Util.closeQuietly(r3)
        L95:
            return r0
        L96:
            r0 = move-exception
        L97:
            if (r3 == 0) goto L9c
            com.google.android.exoplayer2.util.Util.closeQuietly(r3)
        L9c:
            throw r0
        L9d:
            r3 = r1
        L9e:
            if (r3 == 0) goto La3
            com.google.android.exoplayer2.util.Util.closeQuietly(r3)
        La3:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: com.google.android.exoplayer2.upstream.cache.CachedContentIndex.readFile():boolean");
    }

    private void writeFile() throws Throwable {
        Throwable th;
        IOException e;
        DataOutputStream dataOutputStream;
        try {
            try {
                OutputStream outputStreamStartWrite = this.atomicFile.startWrite();
                if (this.bufferedOutputStream == null) {
                    this.bufferedOutputStream = new ReusableBufferedOutputStream(outputStreamStartWrite);
                } else {
                    this.bufferedOutputStream.reset(outputStreamStartWrite);
                }
                dataOutputStream = new DataOutputStream(this.bufferedOutputStream);
            } catch (IOException e2) {
                e = e2;
            } catch (Throwable th2) {
                th = th2;
                Util.closeQuietly((Closeable) null);
                throw th;
            }
            try {
                dataOutputStream.writeInt(1);
                dataOutputStream.writeInt(this.encrypt ? 1 : 0);
                if (this.encrypt) {
                    byte[] bArr = new byte[16];
                    new Random().nextBytes(bArr);
                    dataOutputStream.write(bArr);
                    try {
                        this.cipher.init(1, this.secretKeySpec, new IvParameterSpec(bArr));
                        dataOutputStream.flush();
                        dataOutputStream = new DataOutputStream(new CipherOutputStream(this.bufferedOutputStream, this.cipher));
                    } catch (InvalidAlgorithmParameterException | InvalidKeyException e3) {
                        throw new IllegalStateException(e3);
                    }
                }
                dataOutputStream.writeInt(this.keyToContent.size());
                int iHeaderHashCode = 0;
                for (CachedContent cachedContent : this.keyToContent.values()) {
                    cachedContent.writeToStream(dataOutputStream);
                    iHeaderHashCode += cachedContent.headerHashCode();
                }
                dataOutputStream.writeInt(iHeaderHashCode);
                this.atomicFile.endWrite(dataOutputStream);
                Util.closeQuietly((Closeable) null);
            } catch (IOException e4) {
                e = e4;
                throw new Cache.CacheException(e);
            }
        } catch (Throwable th3) {
            th = th3;
            Util.closeQuietly((Closeable) null);
            throw th;
        }
    }

    private void add(CachedContent cachedContent) {
        this.keyToContent.put(cachedContent.key, cachedContent);
        this.idToKey.put(cachedContent.id, cachedContent.key);
    }

    void addNew(CachedContent cachedContent) {
        add(cachedContent);
        this.changed = true;
    }

    private CachedContent addNew(String str, long j) {
        CachedContent cachedContent = new CachedContent(getNewId(this.idToKey), str, j);
        addNew(cachedContent);
        return cachedContent;
    }

    private static Cipher getCipher() throws NoSuchPaddingException, NoSuchAlgorithmException {
        if (Util.SDK_INT == 18) {
            try {
                return Cipher.getInstance("AES/CBC/PKCS5PADDING", "BC");
            } catch (Throwable unused) {
            }
        }
        return Cipher.getInstance("AES/CBC/PKCS5PADDING");
    }

    public static int getNewId(SparseArray<String> sparseArray) {
        int size = sparseArray.size();
        int iKeyAt = size == 0 ? 0 : sparseArray.keyAt(size - 1) + 1;
        if (iKeyAt < 0) {
            iKeyAt = 0;
            while (iKeyAt < size && iKeyAt == sparseArray.keyAt(iKeyAt)) {
                iKeyAt++;
            }
        }
        return iKeyAt;
    }
}
