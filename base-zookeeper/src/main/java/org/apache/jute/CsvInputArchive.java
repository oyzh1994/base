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
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PushbackReader;
import java.io.UnsupportedEncodingException;

/**
 *
 */
class CsvInputArchive implements InputArchive {
    
    private PushbackReader stream;
    
    private class CsvIndex implements Index {
        /**
         * 判断是否done
         *
         * @return 是否满足条件
         */
        public boolean done() {
            char c = '\0';
            try {
                c = (char) stream.read();
                stream.unread(c);
            } catch (IOException ex) {
            }
            return (c == '}') ? true : false;
        }
        /**
         * 执行incr处理
         */
        public void incr() {}
    }
    
    /**
     * 读取字段
     *
     * @param tag tag
     * @return 结果字符串
     * @throws IOException 异常
     */
    private String readField(String tag) throws IOException {
        try {
            StringBuilder buf = new StringBuilder();
            while (true) {
                char c = (char) stream.read();
                switch (c) {
                    case ',':
                        return buf.toString();
                    case '}':
                    case '\n':
                    case '\r':
                        stream.unread(c);
                        return buf.toString();
                    default:
                        buf.append(c);
                }
            }
        } catch (IOException ex) {
            throw new IOException("Error reading "+tag);
        }
    }
    
    /**
     * 获取Archive
     *
     * @param strm strm
     * @return 获取到的Archive
     * @throws UnsupportedEncodingException 异常
     */
    static CsvInputArchive getArchive(InputStream strm)
    throws UnsupportedEncodingException {
        return new CsvInputArchive(strm);
    }
    
    /**
     * Creates a new instance of CsvInputArchive
     *
     * @param in 参数
     */
    public CsvInputArchive(InputStream in)
    throws UnsupportedEncodingException {
        stream = new PushbackReader(new InputStreamReader(in, "UTF-8"));
    }
    
    /**
     * 读取字节
     *
     * @param tag tag
     * @return 处理结果
     * @throws IOException 异常
     */
    public byte readByte(String tag) throws IOException {
        return (byte) readLong(tag);
    }
    
    /**
     * 读取Bool
     *
     * @param tag tag
     * @return 是否满足条件
     * @throws IOException 异常
     */
    public boolean readBool(String tag) throws IOException {
        String sval = readField(tag);
        return "T".equals(sval) ? true : false;
    }
    
    /**
     * 读取Int
     *
     * @param tag tag
     * @return 处理结果
     * @throws IOException 异常
     */
    public int readInt(String tag) throws IOException {
        return (int) readLong(tag);
    }
    
    /**
     * 读取Long
     *
     * @param tag tag
     * @return 处理结果
     * @throws IOException 异常
     */
    public long readLong(String tag) throws IOException {
        String sval = readField(tag);
        try {
            long lval = Long.parseLong(sval);
            return lval;
        } catch (NumberFormatException ex) {
            throw new IOException("Error deserializing "+tag);
        }
    }
    
    /**
     * 读取Float
     *
     * @param tag tag
     * @return 处理结果
     * @throws IOException 异常
     */
    public float readFloat(String tag) throws IOException {
        return (float) readDouble(tag);
    }
    
    /**
     * 读取Double
     *
     * @param tag tag
     * @return 处理结果
     * @throws IOException 异常
     */
    public double readDouble(String tag) throws IOException {
        String sval = readField(tag);
        try {
            double dval = Double.parseDouble(sval);
            return dval;
        } catch (NumberFormatException ex) {
            throw new IOException("Error deserializing "+tag);
        }
    }
    
    /**
     * 读取字符串
     *
     * @param tag tag
     * @return 结果字符串
     * @throws IOException 异常
     */
    public String readString(String tag) throws IOException {
        String sval = readField(tag);
        return Utils.fromCSVString(sval);
        
    }
    
    /**
     * 读取缓冲区
     *
     * @param tag tag
     * @return 结果集合
     * @throws IOException 异常
     */
    public byte[] readBuffer(String tag) throws IOException {
        String sval = readField(tag);
        return Utils.fromCSVBuffer(sval);
    }
    
    /**
     * 读取记录
     *
     * @param r r
     * @param tag tag
     * @throws IOException 异常
     */
    public void readRecord(Record r, String tag) throws IOException {
        r.deserialize(this, tag);
    }
    
    /**
     * 启动记录
     *
     * @param tag tag
     * @throws IOException 异常
     */
    public void startRecord(String tag) throws IOException {
        if (tag != null && !"".equals(tag)) {
            char c1 = (char) stream.read();
            char c2 = (char) stream.read();
            if (c1 != 's' || c2 != '{') {
                throw new IOException("Error deserializing "+tag);
            }
        }
    }
    
    /**
     * 执行end记录处理
     *
     * @param tag tag
     * @throws IOException 异常
     */
    public void endRecord(String tag) throws IOException {
        char c = (char) stream.read();
        if (tag == null || "".equals(tag)) {
            if (c != '\n' && c != '\r') {
                throw new IOException("Error deserializing record.");
            } else {
                return;
            }
        }
        
        if (c != '}') {
            throw new IOException("Error deserializing "+tag);
        }
        c = (char) stream.read();
        if (c != ',') {
            stream.unread(c);
        }
        
        return;
    }
    
    /**
     * 启动Vector
     *
     * @param tag tag
     * @return 处理结果
     * @throws IOException 异常
     */
    public Index startVector(String tag) throws IOException {
        char c1 = (char) stream.read();
        char c2 = (char) stream.read();
        if (c1 != 'v' || c2 != '{') {
            throw new IOException("Error deserializing "+tag);
        }
        return new CsvIndex();
    }
    
    /**
     * 执行endVector处理
     *
     * @param tag tag
     * @throws IOException 异常
     */
    public void endVector(String tag) throws IOException {
        char c = (char) stream.read();
        if (c != '}') {
            throw new IOException("Error deserializing "+tag);
        }
        c = (char) stream.read();
        if (c != ',') {
            stream.unread(c);
        }
        return;
    }
    
    /**
     * 启动映射
     *
     * @param tag tag
     * @return 处理结果
     * @throws IOException 异常
     */
    public Index startMap(String tag) throws IOException {
        char c1 = (char) stream.read();
        char c2 = (char) stream.read();
        if (c1 != 'm' || c2 != '{') {
            throw new IOException("Error deserializing "+tag);
        }
        return new CsvIndex();
    }
    
    /**
     * 执行end映射处理
     *
     * @param tag tag
     * @throws IOException 异常
     */
    public void endMap(String tag) throws IOException {
        char c = (char) stream.read();
        if (c != '}') {
            throw new IOException("Error deserializing "+tag);
        }
        c = (char) stream.read();
        if (c != ',') {
            stream.unread(c);
        }
        return;
    }
}
