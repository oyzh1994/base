/**
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.jute;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.TreeMap;

/**
 *
 */
public class CsvOutputArchive implements OutputArchive {
  /** 官方 3.10 的 OutputArchive 新增抽象方法；CSV/XML 归档用不到字节计数，返回 0。 */
  @Override
  public long getDataSize() {
    return 0;
  }


    private PrintStream stream;
    private boolean isFirst = true;
    
    /**
     * 获取Archive
     *
     * @param strm strm
     * @return 获取到的Archive
     * @throws UnsupportedEncodingException 异常
     */
    static CsvOutputArchive getArchive(OutputStream strm)
    throws UnsupportedEncodingException {
        return new CsvOutputArchive(strm);
    }
    
    /**
     * 执行throw异常On错误处理
     *
     * @param tag tag
     * @throws IOException 异常
     */
    private void throwExceptionOnError(String tag) throws IOException {
        if (stream.checkError()) {
            throw new IOException("Error serializing "+tag);
        }
    }
 
    /**
     * 打印CommaUnlessFirst
     */
    private void printCommaUnlessFirst() {
        if (!isFirst) {
            stream.print(",");
        }
        isFirst = false;
    }
    
    /**
     * Creates a new instance of CsvOutputArchive
     *
     * @param out 参数
     */
    public CsvOutputArchive(OutputStream out)
    throws UnsupportedEncodingException {
        stream = new PrintStream(out, true, "UTF-8");
    }
    
    /**
     * 写入字节
     *
     * @param b 参数
     * @param tag tag
     * @throws IOException 异常
     */
    public void writeByte(byte b, String tag) throws IOException {
        writeLong((long)b, tag);
    }
    
    /**
     * 写入Bool
     *
     * @param b 参数
     * @param tag tag
     * @throws IOException 异常
     */
    public void writeBool(boolean b, String tag) throws IOException {
        printCommaUnlessFirst();
        String val = b ? "T" : "F";
        stream.print(val);
        throwExceptionOnError(tag);
    }
    
    /**
     * 写入Int
     *
     * @param i 参数
     * @param tag tag
     * @throws IOException 异常
     */
    public void writeInt(int i, String tag) throws IOException {
        writeLong((long)i, tag);
    }
    
    /**
     * 写入Long
     *
     * @param l l
     * @param tag tag
     * @throws IOException 异常
     */
    public void writeLong(long l, String tag) throws IOException {
        printCommaUnlessFirst();
        stream.print(l);
        throwExceptionOnError(tag);
    }
    
    /**
     * 写入Float
     *
     * @param f f
     * @param tag tag
     * @throws IOException 异常
     */
    public void writeFloat(float f, String tag) throws IOException {
        writeDouble((double)f, tag);
    }
    
    /**
     * 写入Double
     *
     * @param d d
     * @param tag tag
     * @throws IOException 异常
     */
    public void writeDouble(double d, String tag) throws IOException {
        printCommaUnlessFirst();
        stream.print(d);
        throwExceptionOnError(tag);
    }
    
    /**
     * 写入字符串
     *
     * @param s 参数
     * @param tag tag
     * @throws IOException 异常
     */
    public void writeString(String s, String tag) throws IOException {
        printCommaUnlessFirst();
        stream.print(Utils.toCSVString(s));
        throwExceptionOnError(tag);
    }
    
    /**
     * 写入缓冲区
     *
     * @param buf buf
     * @param tag tag
     * @throws IOException 异常
     */
    public void writeBuffer(byte buf[], String tag)
    throws IOException {
        printCommaUnlessFirst();
        stream.print(Utils.toCSVBuffer(buf));
        throwExceptionOnError(tag);
    }
    
    /**
     * 写入记录
     *
     * @param r r
     * @param tag tag
     * @throws IOException 异常
     */
    public void writeRecord(Record r, String tag) throws IOException {
        if (r == null) {
            return;
        }
        r.serialize(this, tag);
    }
    
    /**
     * 启动记录
     *
     * @param r r
     * @param tag tag
     * @throws IOException 异常
     */
    public void startRecord(Record r, String tag) throws IOException {
        if (tag != null && !"".equals(tag)) {
            printCommaUnlessFirst();
            stream.print("s{");
            isFirst = true;
        }
    }
    
    /**
     * 执行end记录处理
     *
     * @param r r
     * @param tag tag
     * @throws IOException 异常
     */
    public void endRecord(Record r, String tag) throws IOException {
        if (tag == null || "".equals(tag)) {
            stream.print("\n");
            isFirst = true;
        } else {
            stream.print("}");
            isFirst = false;
        }
    }
    
    /**
     * 启动Vector
     *
     * @param v v
     * @param tag tag
     * @throws IOException 异常
     */
    public void startVector(List<?> v, String tag) throws IOException {
        printCommaUnlessFirst();
        stream.print("v{");
        isFirst = true;
    }
    
    /**
     * 执行endVector处理
     *
     * @param v v
     * @param tag tag
     * @throws IOException 异常
     */
    public void endVector(List<?> v, String tag) throws IOException {
        stream.print("}");
        isFirst = false;
    }
    
    /**
     * 启动映射
     *
     * @param v v
     * @param tag tag
     * @throws IOException 异常
     */
    public void startMap(TreeMap<?,?> v, String tag) throws IOException {
        printCommaUnlessFirst();
        stream.print("m{");
        isFirst = true;
    }
    
    /**
     * 执行end映射处理
     *
     * @param v v
     * @param tag tag
     * @throws IOException 异常
     */
    public void endMap(TreeMap<?,?> v, String tag) throws IOException {
        stream.print("}");
        isFirst = false;
    }
}
