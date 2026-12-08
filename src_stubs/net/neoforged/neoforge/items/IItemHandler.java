package net.neoforged.neoforge.items;

/**
 * 编译期兼容层：NeoForge 26.3 已用 transfer.ResourceHandler 取代旧的 items.IItemHandler。
 * 项目源码中仅 MaidFarmMoveTask 保留了一处未使用的 import，故提供最小空接口。
 * TODO: 若后续代码真正使用槽位 API，再补齐 getSlots/getStackInSlot/insertItem/extractItem。
 */
public interface IItemHandler {
}
