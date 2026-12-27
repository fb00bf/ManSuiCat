package com.group_finity.mascot.win;

import com.group_finity.mascot.ai.AiClient;
import com.group_finity.mascot.win.jna.Kernel32;
import com.group_finity.mascot.win.jna.User32;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import java.util.Locale;

/** Identify only the owner of the visible foreground HWND. Window titles can be
 * arbitrary conversation names, browser tabs or terminal commands. */
record WindowsClient(String image, String family) {
    private static final WindowsClient UNKNOWN = new WindowsClient("", "");
    private static final String CODEX_FAMILY = "OpenAI.Codex_2p2nqsd0c76g0";

    static WindowsClient owner(Pointer window) {
        var pid = new IntByReference();
        if (User32.INSTANCE.GetWindowThreadProcessId(window, pid) == 0 || pid.getValue() == 0) return UNKNOWN;
        // JDK 17 ProcessHandle can require additional rights to the other process.
        var kernel = Kernel32.INSTANCE;
        var process = kernel.OpenProcess(Kernel32.PROCESS_QUERY_LIMITED_INFORMATION, false, pid.getValue());
        if (process == null) return UNKNOWN;
        try {
            char[] buffer = new char[1024];
            var length = new IntByReference(buffer.length);
            String path = kernel.QueryFullProcessImageNameW(process, 0, buffer, length)
                    ? new String(buffer, 0, length.getValue()) : "";
            length.setValue(buffer.length);
            String family = kernel.GetPackageFamilyName(process, length, buffer) == 0
                    ? Native.toString(buffer) : "";
            return new WindowsClient(path, family);
        } finally {
            kernel.CloseHandle(process);
        }
    }

    AiClient client() {
        // The Store app kept its package identity when its executable changed to
        // ChatGPT.exe. A different child executable can inherit that identity.
        String path = image.replace('/', '\\').toLowerCase(Locale.ROOT);
        String name = path.substring(path.lastIndexOf('\\') + 1);
        if ((name.isEmpty() || name.equals("chatgpt.exe")) && CODEX_FAMILY.equalsIgnoreCase(family)) {
            return AiClient.CODEX;
        }
        return switch (name) {
            case "codex.exe" -> AiClient.CODEX;
            case "chatgpt.exe" -> family.isEmpty() && path.matches(
                    ".*\\\\windowsapps\\\\openai\\.codex_[^\\\\]+__2p2nqsd0c76g0\\\\app\\\\chatgpt\\.exe")
                    ? AiClient.CODEX : null;
            case "deepseek harness.exe", "deepseekharness.exe", "deepseek-harness.exe" -> AiClient.DEEPSEEK;
            default -> null;
        };
    }
}
