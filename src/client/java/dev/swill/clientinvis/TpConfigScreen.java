package dev.swill.clientinvis;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

public final class TpConfigScreen extends Screen {
    private final Screen parent;

    private TextFieldWidget distanceField;
    private TextFieldWidget stepsField;
    private TextFieldWidget xField;
    private TextFieldWidget yField;
    private TextFieldWidget zField;
    private boolean waitingForKey;

    protected TpConfigScreen(Screen parent) {
        super(Text.literal("ClientInvis TP settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int y = this.height / 6;

        ClientInvisConfig cfg = ClientInvisClient.getConfig();

        distanceField = new TextFieldWidget(this.textRenderer, centerX - 100, y, 200, 20, Text.literal("Forward distance"));
        distanceField.setText(String.valueOf(cfg.teleportDistance));
        addDrawableChild(distanceField);

        stepsField = new TextFieldWidget(this.textRenderer, centerX - 100, y + 24, 200, 20, Text.literal("Packet steps"));
        stepsField.setText(String.valueOf(cfg.packetSteps));
        addDrawableChild(stepsField);

        xField = new TextFieldWidget(this.textRenderer, centerX - 100, y + 48, 64, 20, Text.literal("X"));
        xField.setText(String.valueOf(cfg.targetX));
        addDrawableChild(xField);

        yField = new TextFieldWidget(this.textRenderer, centerX - 32, y + 48, 64, 20, Text.literal("Y"));
        yField.setText(String.valueOf(cfg.targetY));
        addDrawableChild(yField);

        zField = new TextFieldWidget(this.textRenderer, centerX + 36, y + 48, 64, 20, Text.literal("Z"));
        zField.setText(String.valueOf(cfg.targetZ));
        addDrawableChild(zField);

        addDrawableChild(ButtonWidget.builder(Text.literal("Bind TP key: " + InputUtil.fromKeyCode(cfg.teleportKey, 0).getLocalizedText().getString()), b -> {
            waitingForKey = true;
            b.setMessage(Text.literal("Press any key..."));
        }).dimensions(centerX - 100, y + 76, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("TP to coordinates"), b -> {
            applyAndSave();
            ClientInvisConfig c = ClientInvisClient.getConfig();
            if (this.client != null) {
                PacketTeleportController.teleportToWithPackets(this.client, new Vec3d(c.targetX, c.targetY, c.targetZ), c.packetSteps);
            }
        }).dimensions(centerX - 100, y + 100, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), b -> {
            applyAndSave();
            close();
        }).dimensions(centerX - 100, y + 126, 98, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Cancel"), b -> close())
                .dimensions(centerX + 2, y + 126, 98, 20)
                .build());
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waitingForKey) {
            ClientInvisClient.updateTeleportKey(keyCode);
            waitingForKey = false;
            this.clearAndInit();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }

    private void applyAndSave() {
        ClientInvisConfig cfg = ClientInvisClient.getConfig();

        try {
            cfg.teleportDistance = Double.parseDouble(distanceField.getText());
        } catch (Exception ignored) {
        }

        try {
            cfg.packetSteps = Integer.parseInt(stepsField.getText());
        } catch (Exception ignored) {
        }

        try {
            cfg.targetX = Double.parseDouble(xField.getText());
        } catch (Exception ignored) {
        }

        try {
            cfg.targetY = Double.parseDouble(yField.getText());
        } catch (Exception ignored) {
        }

        try {
            cfg.targetZ = Double.parseDouble(zField.getText());
        } catch (Exception ignored) {
        }

        cfg.validate();
        cfg.save();
    }
}
