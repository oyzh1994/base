package cn.oyzh.common.util;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.ArrayUtil;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 反射工具类
 *
 * @author oyzh
 * @since 2024-10-18
 */
public class ReflectUtil {

    /**
     * 私有构造，禁止实例化
     */
    private ReflectUtil() {
    }

    /**
     * 获取对象的字段值
     *
     * @param object    对象
     * @param fieldName 字段名
     * @param <T>       字段值类型
     * @return 字段值
     */
    public static <T> T getFieldValue(Object object, String fieldName) {
        Field field = getField(object.getClass(), fieldName);
        return getFieldValue(field, object);
    }

    /**
     * 获取对象的字段值（含父类字段）
     *
     * @param object    对象
     * @param fieldName 字段名
     * @param <T>       字段值类型
     * @return 字段值
     */
    public static <T> T getFieldValue2(Object object, String fieldName) {
        Field field = getField2(object.getClass(), fieldName);
        return getFieldValue(field, object);
    }

    /**
     * 获取字段值
     *
     * @param field  字段
     * @param object 对象
     * @param <T>    字段值类型
     * @return 字段值，字段为null时返回null
     */
    public static <T> T getFieldValue(Field field, Object object) {
        if (field == null) {
            return null;
        }
        try {
            field.setAccessible(true);
            return (T) field.get(object);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    /**
     * 设置字段值
     *
     * @param field  字段
     * @param value  字段值
     * @param object 对象
     */
    public static void setFieldValue(Field field, Object value, Object object) {
        try {
            field.setAccessible(true);
            field.set(object, value);
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
    }

    /**
     * 设置字段值
     *
     * @param fieldName 字段名
     * @param value     字段值
     * @param object    对象，可为Class对象（表示静态字段）
     */
    public static void setFieldValue(String fieldName, Object value, Object object) {
        Field field;
        if (object instanceof Class<?> clazz) {
            field = getField(clazz, fieldName);
            setFieldValue(field, value, null);
        } else {
            field = getField(object.getClass(), fieldName);
            setFieldValue(field, value, object);
        }
    }

    /**
     * 设置字段值（查找时含父类字段）
     *
     * @param fieldName 字段名
     * @param value     字段值
     * @param object    对象，可为Class对象（表示静态字段）
     */
    public static void setFieldValue2(String fieldName, Object value, Object object) {
        Field field;
        if (object instanceof Class<?> clazz) {
            field = getField2(clazz, fieldName);
            setFieldValue(field, value, null);
        } else {
            field = getField2(object.getClass(), fieldName);
            setFieldValue(field, value, object);
        }
    }

    /**
     * 清空字段值（置为null）
     *
     * @param field  字段
     * @param object 对象
     * @throws SecurityException      访问字段受限时抛出
     * @throws IllegalAccessException 字段不可访问时抛出
     */
    public static void clearFieldValue(Field field, Object object) throws SecurityException, IllegalAccessException {
        field.setAccessible(true);
        field.set(object, null);
    }

    /**
     * 获取字段（含非public字段）
     *
     * @param beanClass 类
     * @param fieldName 字段名
     * @return 字段，未找到时返回null
     * @throws SecurityException 访问字段受限时抛出
     */
    public static Field getField(Class<?> beanClass, String fieldName) throws SecurityException {
        return getField(beanClass, fieldName, true, false);
    }

    /**
     * 获取字段（含非public字段和父类字段）
     *
     * @param beanClass 类
     * @param fieldName 字段名
     * @return 字段，未找到时返回null
     * @throws SecurityException 访问字段受限时抛出
     */
    public static Field getField2(Class<?> beanClass, String fieldName) throws SecurityException {
        return getField(beanClass, fieldName, true, true);
    }

    /**
     * 获取字段
     *
     * @param beanClass    类
     * @param fieldName    字段名
     * @param withDeclared 是否包含非public字段
     * @param withSuper    是否查找父类
     * @return 字段，未找到时返回null
     * @throws SecurityException 访问字段受限时抛出
     */
    public static Field getField(Class<?> beanClass, String fieldName, boolean withDeclared, boolean withSuper) throws SecurityException {
        Class<?> searchType = beanClass;
        Field field = null;
        while (searchType != null) {
            try {
                field = searchType.getField(fieldName);
            } catch (NoSuchFieldException ignore) {
            }
            if (null == field && withDeclared) {
                try {
                    field = searchType.getDeclaredField(fieldName);
                } catch (NoSuchFieldException ignore) {
                }
            }
            if (field != null) {
                break;
            }
            searchType = withSuper ? searchType.getSuperclass() : null;
        }
        return field;
    }

    /**
     * 获取字段数组
     *
     * @param beanClass    类
     * @param withDeclared 是否包含非public字段
     * @param withSuper    是否查找父类
     * @return 字段数组
     * @throws SecurityException 访问字段受限时抛出
     */
    public static Field[] getFields(Class<?> beanClass, boolean withDeclared, boolean withSuper) throws SecurityException {
        Field[] allFields = null;
        Class<?> searchType = beanClass;
        Field[] fields;
        while (searchType != null) {
            if (withDeclared) {
                fields = searchType.getDeclaredFields();
            } else {
                fields = searchType.getFields();
            }
            if (null == allFields) {
                allFields = fields;
            } else {
                allFields = ArrayUtil.append(allFields, fields);
            }
            searchType = withSuper ? searchType.getSuperclass() : null;
        }
        return allFields;
    }

    /**
     * 获取方法
     *
     * @param obj        对象
     * @param methodName 方法名
     * @param paramTypes 参数类型
     * @return 方法，未找到时返回null
     * @throws SecurityException 访问方法受限时抛出
     */
    public static Method getMethod(Object obj, String methodName, Class<?>... paramTypes) throws SecurityException {
        return getMethod(obj.getClass(), methodName, true, false, paramTypes);
    }

    /**
     * 获取方法
     *
     * @param beanClass  类
     * @param methodName 方法名
     * @param paramTypes 参数类型
     * @return 方法，未找到时返回null
     * @throws SecurityException 访问方法受限时抛出
     */
    public static Method getMethod(Class<?> beanClass, String methodName, Class<?>... paramTypes) throws SecurityException {
        return getMethod(beanClass, methodName, true, false, paramTypes);
    }

    /**
     * 获取方法
     *
     * @param beanClass    类
     * @param methodName   方法名
     * @param withDeclared 是否包含非public方法
     * @param withSuper    是否查找父类
     * @param paramTypes   参数类型
     * @return 方法，未找到时返回null
     * @throws SecurityException 访问方法受限时抛出
     */
    public static Method getMethod(Class<?> beanClass, String methodName, boolean withDeclared, boolean withSuper, Class<?>... paramTypes) throws SecurityException {
        Class<?> searchType = beanClass;
        Method method = null;
        while (searchType != null) {
            try {
                method = searchType.getMethod(methodName, paramTypes);
            } catch (NoSuchMethodException ignore) {
            }
            if (null == method && withDeclared) {
                try {
                    method = searchType.getDeclaredMethod(methodName, paramTypes);
                } catch (NoSuchMethodException ignore) {
                }
            }
            if (method != null) {
                break;
            }
            searchType = withSuper ? searchType.getSuperclass() : null;
        }
        return method;
    }

    /**
     * 获取方法，自动判断
     *
     * @param beanClass  类
     * @param methodName 方法名
     * @param paramTypes 参数类型
     * @return 方法，未找到时返回null
     * @throws SecurityException 访问方法受限时抛出
     */
    public static Method getMethodAuto(Class<?> beanClass, String methodName, Class<?>... paramTypes) throws SecurityException {
        Method method = getMethod(beanClass, methodName, false, false, paramTypes);
        if (method == null) {
            method = getMethod(beanClass, methodName, true, false, paramTypes);
        }
        if (method == null) {
            method = getMethod(beanClass, methodName, false, true, paramTypes);
        }
        if (method == null) {
            method = getMethod(beanClass, methodName, true, true, paramTypes);
        }
        return method;
    }

    /**
     * 获取方法数组
     *
     * @param beanClass    类
     * @param withDeclared 是否包含非public方法
     * @param withSuper    是否查找父类
     * @return 方法数组
     * @throws SecurityException 访问方法受限时抛出
     */
    public static Method[] getMethods(Class<?> beanClass, boolean withDeclared, boolean withSuper) throws SecurityException {
        Method[] allMethods = null;
        Class<?> searchType = beanClass;
        Method[] methods;
        while (searchType != null) {
            if (withDeclared) {
                methods = searchType.getDeclaredMethods();
            } else {
                methods = searchType.getMethods();
            }
            if (null == allMethods) {
                allMethods = methods;
            } else {
                allMethods = ArrayUtil.append(allMethods, methods);
            }
            searchType = withSuper ? searchType.getSuperclass() : null;
        }
        return allMethods;
    }

    //    public static Object invoke(Object obj, Method method) throws InvocationTargetException, IllegalAccessException {
    //        if (method == null) {
    //            return null;
    //        }
    //        method.setAccessible(true);
    //        return method.invoke(obj);
    //    }

    /**
     * 根据方法名和参数调用方法
     *
     * @param obj        对象
     * @param methodName 方法名
     * @param params     方法参数
     * @return 方法返回值
     */
    public static Object invoke(Object obj, String methodName, Object... params) {
        Method method;
        if (ArrayUtil.isEmpty(params)) {
            method = getMethodAuto(obj.getClass(), methodName);
        } else {
            Class<?>[] paramTypes = new Class[params.length];
            for (int i = 0; i < params.length; i++) {
                paramTypes[i] = params[i].getClass();
            }
            method = getMethodAuto(obj.getClass(), methodName, paramTypes);
        }
        return invoke(obj, method, params);
    }

    /**
     * 调用
     *
     * @param obj    对象
     * @param method 方法
     * @param params 参数
     * @return 结果
     */
    public static Object invoke(Object obj, Method method, Object... params) {
        if (method == null) {
            throw new NullPointerException("method");
        }
        method.setAccessible(true);
        return invokeOnly(obj, method, params);
    }

    /**
     * 仅调用
     *
     * @param obj    对象
     * @param method 方法
     * @param params 参数
     * @return 结果
     */
    public static Object invokeOnly(Object obj, Method method, Object... params) {
        if (method != null) {
            try {
                return method.invoke(obj, params);
            } catch (Exception ex) {
                JulLog.error("Exception caught", ex);
            }
        }
        return null;
    }

    /**
     * 使方法可访问
     *
     * @param member 成员
     */
    public static void makeAccessible(AccessibleObject member) {
        try {
            member.setAccessible(true);
        } catch (RuntimeException ignored) {
            // 模块化环境可能拒绝授权，仍按原访问权限调用
        }
    }

    /**
     * 加载类，依次尝试指定类加载器、线程上下文类加载器、当前类加载器和启动类加载器。
     *
     * @param className   类名
     * @param classLoader 优先使用的类加载器，可为null
     * @return 类
     * @throws ClassNotFoundException 所有加载器都找不到时抛出
     */
    public static Class<?> loadClass(String className, ClassLoader classLoader) throws ClassNotFoundException {
        return loadClass(className, classLoader, false);
    }

    /**
     * 加载类，依次尝试指定类加载器、线程上下文类加载器、当前类加载器和启动类加载器。
     *
     * @param className   类名
     * @param classLoader 优先使用的类加载器，可为null
     * @param initialize  是否执行静态初始化
     * @return 类
     * @throws ClassNotFoundException 所有加载器都找不到时抛出
     */
    public static Class<?> loadClass(String className, ClassLoader classLoader, boolean initialize)
            throws ClassNotFoundException {
        if (StringUtil.isBlank(className)) {
            throw new ClassNotFoundException(String.valueOf(className));
        }
        List<ClassLoader> loaders = new ArrayList<>(3);
        if (classLoader != null) {
            loaders.add(classLoader);
        }
        ClassLoader contextLoader = Thread.currentThread().getContextClassLoader();
        if (contextLoader != null) {
            loaders.add(contextLoader);
        }
        ClassLoader ownLoader = ReflectUtil.class.getClassLoader();
        if (ownLoader != null) {
            loaders.add(ownLoader);
        }
        for (ClassLoader loader : loaders) {
            try {
                return Class.forName(className, initialize, loader);
            } catch (ClassNotFoundException ignored) {
                // 继续尝试下一个类加载器
            }
        }
        return Class.forName(className, initialize, null);
    }

    /**
     * 创建类实例，自动为非public构造器授权，并还原InvocationTargetException的原始异常。
     *
     * @param type           类型
     * @param parameterTypes 构造参数类型
     * @param arguments      构造参数
     * @return 实例
     * @throws ReflectiveOperationException 反射调用失败
     */
    public static Object newInstance(Class<?> type, Class<?>[] parameterTypes, Object... arguments)
            throws ReflectiveOperationException {
        if (type == null) {
            throw new NullPointerException("type");
        }
        Class<?>[] types = parameterTypes == null ? new Class<?>[0] : parameterTypes;
        Object[] values = arguments == null ? new Object[0] : arguments;
        Constructor<?> constructor;
        try {
            constructor = type.getConstructor(types);
        } catch (NoSuchMethodException ignored) {
            constructor = type.getDeclaredConstructor(types);
        }
        makeAccessible(constructor);
        try {
            return constructor.newInstance(values);
        } catch (InvocationTargetException ex) {
            throw unwrapInvocation(ex);
        }
    }

    /**
     * 按类名创建类实例，类由{@link #loadClass(String, ClassLoader, boolean)}加载。
     *
     * @param className      类名
     * @param classLoader    优先使用的类加载器，可为null
     * @param parameterTypes 构造参数类型
     * @param arguments      构造参数
     * @return 实例
     * @throws ReflectiveOperationException 反射调用失败
     */
    public static Object newInstance(String className, ClassLoader classLoader,
                                     Class<?>[] parameterTypes, Object... arguments)
            throws ReflectiveOperationException {
        Class<?> type = loadClass(className, classLoader, true);
        return newInstance(type, parameterTypes, arguments);
    }

    /**
     * 按方法名调用方法，自动匹配参数类型、为非public方法授权，并还原InvocationTargetException的原始异常。
     *
     * @param target    目标对象，为null时返回null
     * @param methodName 方法名
     * @param arguments  方法参数
     * @return 方法返回值
     * @throws ReflectiveOperationException 反射调用失败
     */
    public static Object invokeChecked(Object target, String methodName, Object... arguments)
            throws ReflectiveOperationException {
        if (target == null) {
            return null;
        }
        Object[] values = arguments == null ? new Object[0] : arguments;
        Method method = findMethod(target.getClass(), methodName, values);
        if (method == null) {
            throw new NoSuchMethodException(target.getClass().getName() + "." + methodName);
        }
        return invokeChecked(target, method, values);
    }

    /**
     * 调用指定方法，自动为非public方法授权，并还原InvocationTargetException的原始异常。
     *
     * @param target    目标对象
     * @param method    方法
     * @param arguments 方法参数
     * @return 方法返回值
     * @throws ReflectiveOperationException 反射调用失败
     */
    public static Object invokeChecked(Object target, Method method, Object... arguments)
            throws ReflectiveOperationException {
        if (method == null) {
            throw new NoSuchMethodException("method");
        }
        makeAccessible(method);
        try {
            return method.invoke(target, arguments == null ? new Object[0] : arguments);
        } catch (InvocationTargetException ex) {
            throw unwrapInvocation(ex);
        }
    }

    /**
     * 判断对象类型或接口名是否匹配指定类名之一。
     *
     * @param value      对象
     * @param classNames 类名，可为null
     * @return 匹配返回true
     */
    public static boolean isType(Object value, String... classNames) {
        if (value == null || ArrayUtil.isEmpty(classNames)) {
            return false;
        }
        return isType(value.getClass(), classNames);
    }

    /**
     * 判断是否为类型
     *
     * @param type 类型
     * @param classNames 类Names
     * @return 是否满足条件
     */
    private static boolean isType(Class<?> type, String[] classNames) {
        if (type == null) {
            return false;
        }
        for (String className : classNames) {
            if (type.getName().equals(className)) {
                return true;
            }
        }
        for (Class<?> interfaceType : type.getInterfaces()) {
            if (isType(interfaceType, classNames)) {
                return true;
            }
        }
        return isType(type.getSuperclass(), classNames);
    }

    /**
     * 查找方法
     *
     * @param type 类型
     * @param methodName 方法名称
     * @param arguments arguments
     * @return 处理结果
     */
    private static Method findMethod(Class<?> type, String methodName, Object[] arguments) {
        List<Method> candidates = new ArrayList<>();
        Collections.addAll(candidates, type.getMethods());
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (!candidates.contains(method)) {
                    candidates.add(method);
                }
            }
        }
        for (Method method : candidates) {
            if (method.getName().equals(methodName)
                    && method.getParameterCount() == arguments.length
                    && accepts(method.getParameterTypes(), arguments)) {
                return method;
            }
        }
        return null;
    }

    /**
     * 判断是否accepts
     *
     * @param parameterTypes parameterTypes
     * @param arguments arguments
     * @return 是否满足条件
     */
    private static boolean accepts(Class<?>[] parameterTypes, Object[] arguments) {
        for (int i = 0; i < parameterTypes.length; i++) {
            Object argument = arguments[i];
            if (argument == null) {
                if (parameterTypes[i].isPrimitive()) {
                    return false;
                }
            } else if (!wrap(parameterTypes[i]).isInstance(argument)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 包装
     *
     * @param type 类型
     * @return 处理结果
     */
    private static Class<?> wrap(Class<?> type) {
        if (!type.isPrimitive()) {
            return type;
        }
        if (type == boolean.class) {
            return Boolean.class;
        }
        if (type == byte.class) {
            return Byte.class;
        }
        if (type == short.class) {
            return Short.class;
        }
        if (type == int.class) {
            return Integer.class;
        }
        if (type == long.class) {
            return Long.class;
        }
        if (type == float.class) {
            return Float.class;
        }
        if (type == double.class) {
            return Double.class;
        }
        if (type == char.class) {
            return Character.class;
        }
        return type;
    }

    /**
     * 解包Invocation
     *
     * @param ex 异常
     * @return 处理结果
     */
    private static ReflectiveOperationException unwrapInvocation(InvocationTargetException ex) {
        Throwable cause = ex.getCause();
        if (cause instanceof ReflectiveOperationException reflectionException) {
            return reflectionException;
        }
        if (cause instanceof RuntimeException runtimeException) {
            throw runtimeException;
        }
        if (cause instanceof Error error) {
            throw error;
        }
        return ex;
    }

    /**
     * Object类的方法名缓存
     */
    private static List<String> objectMethodNames;

    /**
     * 获取Object类定义的方法名列表
     *
     * @return Object类方法名列表
     */
    public static List<String> objectMethodNames() {
        if (objectMethodNames == null) {
            objectMethodNames = new ArrayList<>();
            objectMethodNames.add("toString");
            objectMethodNames.add("notify");
            objectMethodNames.add("notifyAll");
            objectMethodNames.add("wait");
            objectMethodNames.add("getClass");
            objectMethodNames.add("hashCode");
            objectMethodNames.add("equals");
            objectMethodNames.add("clone");
            objectMethodNames.add("finalize");
        }
        return objectMethodNames;
    }
}
