package extras;

import com.sun.jna.Native;
import com.sun.jna.WString;
import com.sun.jna.platform.win32.Netapi32Util;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.win32.StdCallLibrary;


public class InvokeWindowApi {
    public interface User32 extends StdCallLibrary {
        User32 INSTANCE = Native.load("user32", User32.class);

        int MessageBox(
                long hWnd,
                WString text,
                WString caption,
                int type
        );
    }

    public static void main(String[] args) {
        User32.INSTANCE.MessageBox(0, new WString("Essoteric Dictionary ><"),
                new WString("Invoking windows API"), 0);
    }


}
