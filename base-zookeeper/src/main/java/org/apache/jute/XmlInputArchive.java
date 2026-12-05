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

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
/**
 *
 */
class XmlInputArchive implements InputArchive {

    static private class Value {
        private String type;
        private StringBuffer sb;

        /**
         * 构造Value实例
         *
         * @param t 参数
         */
        public Value(String t) {
            type = t;
            sb = new StringBuffer();
        }
        /**
         * 添加Chars
         *
         * @param buf buf
         * @param offset 偏移量
         * @param len len
         */
        public void addChars(char[] buf, int offset, int len) {
            sb.append(buf, offset, len);
        }
        /**
         * 获取值
         *
         * @return 获取到的值
         */
        public String getValue() { return sb.toString(); }
        /**
         * 获取类型
         *
         * @return 获取到的类型
         */
        public String getType() { return type; }
    }

    private static class XMLParser extends DefaultHandler {
        private boolean charsValid = false;

        private ArrayList<Value> valList;

        /**
         * 构造XMLParser实例
         *
         * @param vlist vlist
         */
        private XMLParser(ArrayList<Value> vlist) {
            valList = vlist;
        }

        /**
         * 启动文档
         *
         * @throws SAXException 异常
         */
        public void startDocument() throws SAXException {}

        /**
         * 执行end文档处理
         *
         * @throws SAXException 异常
         */
        public void endDocument() throws SAXException {}

        /**
         * 启动元素
         *
         * @param ns ns
         * @param sname sname
         * @param qname qname
         * @param attrs attrs
         * @throws SAXException 异常
         */
        public void startElement(String ns,
                String sname,
                String qname,
                Attributes attrs) throws SAXException {
            charsValid = false;
            if ("boolean".equals(qname) ||
                    "i4".equals(qname) ||
                    "int".equals(qname) ||
                    "string".equals(qname) ||
                    "double".equals(qname) ||
                    "ex:i1".equals(qname) ||
                    "ex:i8".equals(qname) ||
                    "ex:float".equals(qname)) {
                charsValid = true;
                valList.add(new Value(qname));
            } else if ("struct".equals(qname) ||
                "array".equals(qname)) {
                valList.add(new Value(qname));
            }
        }

        /**
         * 执行end元素处理
         *
         * @param ns ns
         * @param sname sname
         * @param qname qname
         * @throws SAXException 异常
         */
        public void endElement(String ns,
                String sname,
                String qname) throws SAXException {
            charsValid = false;
            if ("struct".equals(qname) ||
                    "array".equals(qname)) {
                valList.add(new Value("/"+qname));
            }
        }

        /**
         * 执行characters处理
         *
         * @param buf buf
         * @param offset 偏移量
         * @param len len
         * @throws SAXException 异常
         */
        public void characters(char buf[], int offset, int len)
        throws SAXException {
            if (charsValid) {
                Value v = valList.get(valList.size()-1);
                v.addChars(buf, offset,len);
            }
        }

    }

    private class XmlIndex implements Index {
        /**
         * 判断是否done
         *
         * @return 是否满足条件
         */
        public boolean done() {
            Value v = valList.get(vIdx);
            if ("/array".equals(v.getType())) {
                valList.set(vIdx, null);
                vIdx++;
                return true;
            } else {
                return false;
            }
        }
        /**
         * 执行incr处理
         */
        public void incr() {}
    }

    private ArrayList<Value> valList;
    private int vLen;
    private int vIdx;

    /**
     * 获取下一个
     *
     * @return 处理结果
     * @throws IOException 异常
     */
    private Value next() throws IOException {
        if (vIdx < vLen) {
            Value v = valList.get(vIdx);
            valList.set(vIdx, null);
            vIdx++;
            return v;
        } else {
            throw new IOException("Error in deserialization.");
        }
    }

    /**
     * 获取Archive
     *
     * @param strm strm
     * @return 获取到的Archive
     * @throws ParserConfigurationException 异常
     * @throws SAXException 异常
     * @throws IOException 异常
     */
    static XmlInputArchive getArchive(InputStream strm)
    throws ParserConfigurationException, SAXException, IOException {
        return new XmlInputArchive(strm);
    }

    /**
     * Creates a new instance of BinaryInputArchive
     *
     * @param in 参数
     */
    public XmlInputArchive(InputStream in)
    throws ParserConfigurationException, SAXException, IOException {
        valList = new ArrayList<Value>();
        DefaultHandler handler = new XMLParser(valList);
        SAXParserFactory factory = SAXParserFactory.newInstance();
        SAXParser parser = factory.newSAXParser();
        parser.parse(in, handler);
        vLen = valList.size();
        vIdx = 0;
    }

    /**
     * 读取字节
     *
     * @param tag tag
     * @return 处理结果
     * @throws IOException 异常
     */
    public byte readByte(String tag) throws IOException {
        Value v = next();
        if (!"ex:i1".equals(v.getType())) {
            throw new IOException("Error deserializing "+tag+".");
        }
        return Byte.parseByte(v.getValue());
    }

    /**
     * 读取Bool
     *
     * @param tag tag
     * @return 是否满足条件
     * @throws IOException 异常
     */
    public boolean readBool(String tag) throws IOException {
        Value v = next();
        if (!"boolean".equals(v.getType())) {
            throw new IOException("Error deserializing "+tag+".");
        }
        return "1".equals(v.getValue());
    }

    /**
     * 读取Int
     *
     * @param tag tag
     * @return 处理结果
     * @throws IOException 异常
     */
    public int readInt(String tag) throws IOException {
        Value v = next();
        if (!"i4".equals(v.getType()) &&
                !"int".equals(v.getType())) {
            throw new IOException("Error deserializing "+tag+".");
        }
        return Integer.parseInt(v.getValue());
    }

    /**
     * 读取Long
     *
     * @param tag tag
     * @return 处理结果
     * @throws IOException 异常
     */
    public long readLong(String tag) throws IOException {
        Value v = next();
        if (!"ex:i8".equals(v.getType())) {
            throw new IOException("Error deserializing "+tag+".");
        }
        return Long.parseLong(v.getValue());
    }

    /**
     * 读取Float
     *
     * @param tag tag
     * @return 处理结果
     * @throws IOException 异常
     */
    public float readFloat(String tag) throws IOException {
        Value v = next();
        if (!"ex:float".equals(v.getType())) {
            throw new IOException("Error deserializing "+tag+".");
        }
        return Float.parseFloat(v.getValue());
    }

    /**
     * 读取Double
     *
     * @param tag tag
     * @return 处理结果
     * @throws IOException 异常
     */
    public double readDouble(String tag) throws IOException {
        Value v = next();
        if (!"double".equals(v.getType())) {
            throw new IOException("Error deserializing "+tag+".");
        }
        return Double.parseDouble(v.getValue());
    }

    /**
     * 读取字符串
     *
     * @param tag tag
     * @return 结果字符串
     * @throws IOException 异常
     */
    public String readString(String tag) throws IOException {
        Value v = next();
        if (!"string".equals(v.getType())) {
            throw new IOException("Error deserializing "+tag+".");
        }
        return Utils.fromXMLString(v.getValue());
    }

    /**
     * 读取缓冲区
     *
     * @param tag tag
     * @return 结果集合
     * @throws IOException 异常
     */
    public byte[] readBuffer(String tag) throws IOException {
        Value v = next();
        if (!"string".equals(v.getType())) {
            throw new IOException("Error deserializing "+tag+".");
        }
        return Utils.fromXMLBuffer(v.getValue());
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
        Value v = next();
        if (!"struct".equals(v.getType())) {
            throw new IOException("Error deserializing "+tag+".");
        }
    }

    /**
     * 执行end记录处理
     *
     * @param tag tag
     * @throws IOException 异常
     */
    public void endRecord(String tag) throws IOException {
        Value v = next();
        if (!"/struct".equals(v.getType())) {
            throw new IOException("Error deserializing "+tag+".");
        }
    }

    /**
     * 启动Vector
     *
     * @param tag tag
     * @return 处理结果
     * @throws IOException 异常
     */
    public Index startVector(String tag) throws IOException {
        Value v = next();
        if (!"array".equals(v.getType())) {
            throw new IOException("Error deserializing "+tag+".");
        }
        return new XmlIndex();
    }

    /**
     * 执行endVector处理
     *
     * @param tag tag
     * @throws IOException 异常
     */
    public void endVector(String tag) throws IOException {}

    /**
     * 启动映射
     *
     * @param tag tag
     * @return 处理结果
     * @throws IOException 异常
     */
    public Index startMap(String tag) throws IOException {
        return startVector(tag);
    }

    /**
     * 执行end映射处理
     *
     * @param tag tag
     * @throws IOException 异常
     */
    public void endMap(String tag) throws IOException { endVector(tag); }

}
