// 原测试依赖 base-zookeeper 内联的 ZooKeeper.ZKWatchManager；官方 zk 包无此内部类，整段注释保留待清理
// package org.apache.zookeeper;
//
// import org.junit.Test;
//
// import java.lang.reflect.Field;
// import java.util.HashMap;
// import java.util.HashSet;
// import java.util.Map;
// import java.util.Set;
//
// import static org.junit.Assert.assertTrue;
//
// /**
//  * base-zookeeper 内联源码确定性 bug 回归测试
//  */
// public class ZookeeperCoreRegressionTest {
//
//     /**
//      * 节点删除时应把 existWatches 中该路径的 watcher 一并触发；
//      * 旧实现 remove 一次后又在 if 内 remove 一次（返回 null），导致 watcher 丢失。
//      */
//     @Test
//     public void nodeDeletedMaterializesExistWatches() throws Exception {
//         ZooKeeper.ZKWatchManager manager = new ZooKeeper.ZKWatchManager(true);
//
//         Watcher existsWatcher = event -> {
//         };
//         String path = "/node-to-delete";
//
//         // 通过反射把 watcher 放进 existWatches（字段为 private）
//         Field field = ZooKeeper.ZKWatchManager.class.getDeclaredField("existWatches");
//         field.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Map<String, Set<Watcher>> existWatches = (Map<String, Set<Watcher>>) field.get(manager);
//         Set<Watcher> watchers = new HashSet<>();
//         watchers.add(existsWatcher);
//         existWatches.put(path, watchers);
//
//         Set<Watcher> fired = manager.materialize(
//                 Watcher.Event.KeeperState.SyncConnected,
//                 Watcher.Event.EventType.NodeDeleted,
//                 path);
//
//         assertTrue("NodeDeleted 必须触发 existWatches 中该路径的 watcher", fired.contains(existsWatcher));
//     }
// }
