package com.moonskulleu.underdroid.xserver.extensions;

import static com.moonskulleu.underdroid.xserver.XClientRequestHandler.RESPONSE_CODE_SUCCESS;

import com.moonskulleu.underdroid.xconnector.XInputStream;
import com.moonskulleu.underdroid.xconnector.XOutputStream;
import com.moonskulleu.underdroid.xconnector.XStreamLock;
import com.moonskulleu.underdroid.xserver.ChildDrawable;
import com.moonskulleu.underdroid.xserver.Drawable;
import com.moonskulleu.underdroid.xserver.Window;
import com.moonskulleu.underdroid.xserver.XClient;
import com.moonskulleu.underdroid.xserver.XLock;
import com.moonskulleu.underdroid.xserver.XServer;
import com.moonskulleu.underdroid.xserver.errors.BadAccess;
import com.moonskulleu.underdroid.xserver.errors.BadImplementation;
import com.moonskulleu.underdroid.xserver.errors.BadMatch;
import com.moonskulleu.underdroid.xserver.errors.BadValue;
import com.moonskulleu.underdroid.xserver.errors.BadWindow;
import com.moonskulleu.underdroid.xserver.errors.XRequestError;

import java.io.IOException;

public class XComposite extends Extension {
    public static final byte MAJOR_VERSION = 0;
    public static final byte MINOR_VERSION = 1;

    public enum UpdateMode {REDIRECT_AUTOMATIC, REDIRECT_MANUAL}

    private static abstract class ClientOpcodes {
        private static final byte QUERY_VERSION = 0;
        private static final byte REDIRECT_WINDOW = 1;
        private static final byte UNREDIRECT_WINDOW = 3;
    }

    public XComposite(XServer xServer, byte majorOpcode) {
        super(xServer, majorOpcode);
    }

    @Override
    public String getName() {
        return "Composite";
    }

    private void queryVersion(XClient client, XInputStream inputStream, XOutputStream outputStream) throws IOException, XRequestError {
        inputStream.skip(8);

        try (XStreamLock lock = outputStream.lock()) {
            outputStream.writeByte(RESPONSE_CODE_SUCCESS);
            outputStream.writeByte((byte)0);
            outputStream.writeShort(client.getSequenceNumber());
            outputStream.writeInt(0);
            outputStream.writeInt(MAJOR_VERSION);
            outputStream.writeInt(MINOR_VERSION);
            outputStream.writePad(16);
        }
    }

    private void redirectWindow(XClient client, XInputStream inputStream, XOutputStream outputStream) throws IOException, XRequestError {
        int windowId = inputStream.readInt();
        byte updateMode = inputStream.readByte();
        inputStream.skip(3);

        Window window = xServer.windowManager.getWindow(windowId);
        if (window == null) throw new BadWindow(windowId);

        if (window == xServer.windowManager.rootWindow) throw new BadMatch();
        if (window.getTag("compositeRedirectParent") != null) throw new BadAccess();

        Window parent = window.getParent();
        window.setTag("compositeRedirectParent", parent);
        window.getContent().setOffscreenStorage(true);
        xServer.windowManager.triggerOnChangeWindowZOrder(window);

        if (updateMode == UpdateMode.REDIRECT_AUTOMATIC.ordinal()) {
            Drawable parentContent = parent.getContent();
            parentContent.setChildDrawable(new ChildDrawable(window.getContent(), 0, 0));
        }
    }

    private void unredirectWindow(XClient client, XInputStream inputStream, XOutputStream outputStream) throws IOException, XRequestError {
        int windowId = inputStream.readInt();
        byte updateMode = inputStream.readByte();
        inputStream.skip(3);

        Window window = xServer.windowManager.getWindow(windowId);
        if (window == null) throw new BadWindow(windowId);

        Window oldParent = (Window)window.getTag("compositeRedirectParent");
        if (oldParent == null) throw new BadValue(windowId);

        window.removeTag("compositeRedirectParent");
        window.getContent().setOffscreenStorage(false);
        oldParent.getContent().setChildDrawable(null);
        xServer.windowManager.triggerOnChangeWindowZOrder(window);
    }

    @Override
    public void handleRequest(XClient client, XInputStream inputStream, XOutputStream outputStream) throws IOException, XRequestError {
        int opcode = client.getRequestData();

        switch (opcode) {
            case ClientOpcodes.QUERY_VERSION :
                queryVersion(client, inputStream, outputStream);
                break;
            case ClientOpcodes.REDIRECT_WINDOW :
                try (XLock lock = xServer.lock(XServer.Lockable.WINDOW_MANAGER, XServer.Lockable.DRAWABLE_MANAGER)) {
                    redirectWindow(client, inputStream, outputStream);
                }
                break;
            case ClientOpcodes.UNREDIRECT_WINDOW:
                try (XLock lock = xServer.lock(XServer.Lockable.WINDOW_MANAGER, XServer.Lockable.DRAWABLE_MANAGER)) {
                    unredirectWindow(client, inputStream, outputStream);
                }
                break;
            default:
                throw new BadImplementation();
        }
    }
}
