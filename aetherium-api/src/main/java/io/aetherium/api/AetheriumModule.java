package io.aetherium.api;
/** Contract implemented by loadable AETHERIUM modules. */
public interface AetheriumModule {
    ModuleDescriptor descriptor();
    default void onEnable(ModuleContext context) {}
    default void onDisable(ModuleContext context) {}
}
