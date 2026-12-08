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
import java.util.List;
import java.util.Stack;
import java.util.TreeMap;

/**
 *
 */
class XmlOutputArchive implements OutputArchive {
  /** 官方 3.10 的 OutputArchive 新增抽象方法；XML 归档用不到字节计数，返回 0。 */
  @Override
  public long getDataSize() {
    return 0;
  }


    private PrintStream stream;
    
    private int indent = 0;
    
    private Stack<String> compoundStack;
    
    /**
     * 放入Indent
     */
    private void putIndent() {
        StringBuilder sb = new StringBuilder("");
        for (int idx = 0; idx < indent; idx++) {
            sb.append("  ");
        }
        stream.print(sb.toString());
    }
    
    /**
     * 添加Indent
     */
    private void addIndent() {
        indent++;
    }
    
    /**
     * 关闭Indent
     */
    private void closeIndent() {
        indent--;
    }
    
    /**
     * 打印BeginEnvelope
     *
     * @param tag tag
     */
    private void printBeginEnvelope(String tag) {
        if (!compoundStack.empty()) {
            String s = compoundStack.peek();
            if ("struct".equals(s)) {
                putIndent();
                stream.print("<member>\n");
                addIndent();
                putIndent();
                stream.print("<name>"+tag+"</name>\n");
                putIndent();
                stream.print("<value>");
            } else if ("vector".equals(s)) {
                stream.print("<value>");
            } else if ("map".equals(s)) {
                stream.print("<value>");
            }
        } else {
            stream.print("<value>");
        }
    }
    
    /**
     * 打印EndEnvelope
     *
     * @param tag tag
     */
    private void printEndEnvelope(String tag) {
        if (!compoundStack.empty()) {
            String s = compoundStack.peek();
            if ("struct".equals(s)) {
                stream.print("</value>\n");
                closeIndent();
                putIndent();
                stream.print("</member>\n");
            } else if ("vector".equals(s)) {
                stream.print("</value>\n");
            } else if ("map".equals(s)) {
                stream.print("</value>\n");
            }
        } else {
            stream.print("</value>\n");
        }
    }
    
    /**
     * 执行insideVector处理
     *
     * @param tag tag
     */
    private void insideVector(String tag) {
        printBeginEnvelope(tag);
        compoundStack.push("vector");
    }
    
    /**
     * 执行outsideVector处理
     *
     * @param tag tag
     * @throws IOException 异常
     */
    private void outsideVector(String tag) throws IOException {
        String s = compoundStack.pop();
        if (!"vector".equals(s)) {
            throw new IOException("Error serializing vector.");
        }
        printEndEnvelope(tag);
    }
    
    /**
     * 执行inside映射处理
     *
     * @param tag tag
     */
    private void insideMap(String tag) {
        printBeginEnvelope(tag);
        compoundStack.push("map");
    }
    
    /**
     * 执行outside映射处理
     *
     * @param tag tag
     * @throws IOException 异常
     */
    private void outsideMap(String tag) throws IOException {
        String s = compoundStack.pop();
        if (!"map".equals(s)) {
            throw new IOException("Error serializing map.");
        }
        printEndEnvelope(tag);
    }
    
    /**
     * 执行inside记录处理
     *
     * @param tag tag
     */
    private void insideRecord(String tag) {
        printBeginEnvelope(tag);
        compoundStack.push("struct");
    }
    
    /**
     * 执行outside记录处理
     *
     * @param tag tag
     * @throws IOException 异常
     */
    private void outsideRecord(String tag) throws IOException {
        String s = compoundStack.pop();
        if (!"struct".equals(s)) {
            throw new IOException("Error serializing record.");
        }
        printEndEnvelope(tag);
    }
    
    /**
     * 获取Archive
     *
     * @param strm strm
     * @return 获取到的Archive
     */
    static XmlOutputArchive getArchive(OutputStream strm) {
        return new XmlOutputArchive(strm);
    }
    
    /**
     * Creates a new instance of XmlOutputArchive
     *
     * @param out 参数
     */
    public XmlOutputArchive(OutputStream out) {
        stream = new PrintStream(out);
        compoundStack = new Stack<String>();
    }
    
    /**
     * 写入字节
     *
     * @param b 参数
     * @param tag tag
     * @throws IOException 异常
     */
    public void writeByte(byte b, String tag) throws IOException {
        printBeginEnvelope(tag);
        stream.print("<ex:i1>");
        stream.print(Byte.toString(b));
        stream.print("</ex:i1>");
        printEndEnvelope(tag);
    }
    
    /**
     * 写入Bool
     *
     * @param b 参数
     * @param tag tag
     * @throws IOException 异常
     */
    public void writeBool(boolean b, String tag) throws IOException {
        printBeginEnvelope(tag);
        stream.print("<boolean>");
        stream.print(b ? "1" : "0");
        stream.print("</boolean>");
        printEndEnvelope(tag);
    }
    
    /**
     * 写入Int
     *
     * @param i 参数
     * @param tag tag
     * @throws IOException 异常
     */
    public void writeInt(int i, String tag) throws IOException {
        printBeginEnvelope(tag);
        stream.print("<i4>");
        stream.print(Integer.toString(i));
        stream.print("</i4>");
        printEndEnvelope(tag);
    }
    
    /**
     * 写入Long
     *
     * @param l l
     * @param tag tag
     * @throws IOException 异常
     */
    public void writeLong(long l, String tag) throws IOException {
        printBeginEnvelope(tag);
        stream.print("<ex:i8>");
        stream.print(Long.toString(l));
        stream.print("</ex:i8>");
        printEndEnvelope(tag);
    }
    
    /**
     * 写入Float
     *
     * @param f f
     * @param tag tag
     * @throws IOException 异常
     */
    public void writeFloat(float f, String tag) throws IOException {
        printBeginEnvelope(tag);
        stream.print("<ex:float>");
        stream.print(Float.toString(f));
        stream.print("</ex:float>");
        printEndEnvelope(tag);
    }
    
    /**
     * 写入Double
     *
     * @param d d
     * @param tag tag
     * @throws IOException 异常
     */
    public void writeDouble(double d, String tag) throws IOException {
        printBeginEnvelope(tag);
        stream.print("<double>");
        stream.print(Double.toString(d));
        stream.print("</double>");
        printEndEnvelope(tag);
    }
    
    /**
     * 写入字符串
     *
     * @param s 参数
     * @param tag tag
     * @throws IOException 异常
     */
    public void writeString(String s, String tag) throws IOException {
        printBeginEnvelope(tag);
        stream.print("<string>");
        stream.print(Utils.toXMLString(s));
        stream.print("</string>");
        printEndEnvelope(tag);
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
        printBeginEnvelope(tag);
        stream.print("<string>");
        stream.print(Utils.toXMLBuffer(buf));
        stream.print("</string>");
        printEndEnvelope(tag);
    }
    
    /**
     * 写入记录
     *
     * @param r r
     * @param tag tag
     * @throws IOException 异常
     */
    public void writeRecord(Record r, String tag) throws IOException {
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
        insideRecord(tag);
        stream.print("<struct>\n");
        addIndent();
    }
    
    /**
     * 执行end记录处理
     *
     * @param r r
     * @param tag tag
     * @throws IOException 异常
     */
    public void endRecord(Record r, String tag) throws IOException {
        closeIndent();
        putIndent();
        stream.print("</struct>");
        outsideRecord(tag);
    }
    
    /**
     * 启动Vector
     *
     * @param v v
     * @param tag tag
     * @throws IOException 异常
     */
    public void startVector(List<?> v, String tag) throws IOException {
        insideVector(tag);
        stream.print("<array>\n");
        addIndent();
    }
    
    /**
     * 执行endVector处理
     *
     * @param v v
     * @param tag tag
     * @throws IOException 异常
     */
    public void endVector(List<?> v, String tag) throws IOException {
        closeIndent();
        putIndent();
        stream.print("</array>");
        outsideVector(tag);
    }
    
    /**
     * 启动映射
     *
     * @param v v
     * @param tag tag
     * @throws IOException 异常
     */
    public void startMap(TreeMap<?,?> v, String tag) throws IOException {
        insideMap(tag);
        stream.print("<array>\n");
        addIndent();
    }
    
    /**
     * 执行end映射处理
     *
     * @param v v
     * @param tag tag
     * @throws IOException 异常
     */
    public void endMap(TreeMap<?,?> v, String tag) throws IOException {
        closeIndent();
        putIndent();
        stream.print("</array>");
        outsideMap(tag);
    }

}
