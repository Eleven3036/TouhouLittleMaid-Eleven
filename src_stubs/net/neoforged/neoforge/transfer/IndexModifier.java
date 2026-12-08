package net.neoforged.neoforge.transfer;

/**
 * 直接修改指定槽位内容的函数式接口。
 */
@FunctionalInterface
public interface IndexModifier<T extends Resource> {
    void modify(int index, T resource, int amount);
}
