package com.moonskulleu.underdroid.xserver.extensions;

import static com.moonskulleu.underdroid.xserver.XClientRequestHandler.RESPONSE_CODE_SUCCESS;

import com.moonskulleu.underdroid.xconnector.XInputStream;
import com.moonskulleu.underdroid.xconnector.XOutputStream;
import com.moonskulleu.underdroid.xconnector.XStreamLock;
import com.moonskulleu.underdroid.xserver.XClient;
import com.moonskulleu.underdroid.xserver.XServer;
import com.moonskulleu.underdroid.xserver.errors.BadImplementation;
import com.moonskulleu.underdroid.xserver.errors.XRequestError;

import java.io.IOException;

public class GenericEventExtension extends Extension {
    public static final byte MAJOR_VERSION = 1;
    public static final byte MINOR_VERSION = 0;

    public GenericEventExtension(XServer xServer, byte majorOpcode) {
        super(xServer, majorOpcode);
    }

    @Override
    public String getName() {
        return "Generic Event Extension";
    }

    @Override
    public void handleRequest(XClient client, XInputStream inputStream, XOutputStream outputStream) throws IOException, XRequestError {
        int opcode = client.getRequestData();
        if (opcode != 0) throw new BadImplementation();
        inputStream.skip(4);

        try (XStreamLock lock = outputStream.lock()) {
            outputStream.writeByte(RESPONSE_CODE_SUCCESS);
            outputStream.writeByte((byte)0);
            outputStream.writeShort(client.getSequenceNumber());
            outputStream.writeInt(0);
            outputStream.writeShort(MAJOR_VERSION);
            outputStream.writeShort(MINOR_VERSION);
            outputStream.writePad(20);
        }
    }
}
