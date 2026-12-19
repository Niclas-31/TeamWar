package de.niclasl.teamwar.client.screen;

import de.niclasl.teamwar.network.CancelEventPayload;
import de.niclasl.voxapi.teamwar.calendar.CalendarClientCache;
import de.niclasl.voxapi.teamwar.calendar.CalendarEventStatus;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.NonNull;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

public class CancelScreen extends Screen {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private UUID selectedEventId;

    private List<CalendarClientCache.CalendarEventData> plannedEvents;

    public CancelScreen() {
        super(Component.translatable("gui.teamwar.calendar.cancel.title"));
    }

    @Override
    protected void init() {
        super.init();

        plannedEvents = CalendarClientCache.getEvents().stream()
                .filter(event ->
                        event.status() == CalendarEventStatus.PLANNED)
                .sorted(java.util.Comparator.comparingLong(
                        CalendarClientCache.CalendarEventData::startTime))
                .toList();

        addEventButtons();

        addRenderableWidget(Button.builder(
                Component.translatable("gui.teamwar.calendar.cancel.confirm"),
                _ -> cancelSelectedEvent()
        ).bounds(
                width / 2 - 100,
                height - 50,
                120,
                20
        ).build());
    }

    private void addEventButtons() {
        int startY = 60;
        int rowHeight = 65;
        int spacing = 8;

        for (int i = 0; i < plannedEvents.size(); i++) {
            CalendarClientCache.CalendarEventData event = plannedEvents.get(i);

            int y = startY + i * (rowHeight + spacing);

            addRenderableWidget(Button.builder(
                    Component.translatable("gui.teamwar.calendar.cancel.select"),
                    _ -> selectedEventId = event.id()
            ).bounds(
                    width / 2 + 100,
                    y + 20,
                    90,
                    20
            ).build());
        }
    }

    private void cancelSelectedEvent() {
        if (selectedEventId == null) {
            return;
        }

        CalendarClientCache.CalendarEventData event = CalendarClientCache.getEvent(selectedEventId);

        if (event == null || event.status() != CalendarEventStatus.PLANNED) {
            return;
        }

        ClientPacketDistributor.sendToServer(new CancelEventPayload(selectedEventId));

        selectedEventId = null;
        onClose();
    }

    private static String formatTime(long timestamp) {
        return LocalDateTime.ofInstant(
                Instant.ofEpochMilli(timestamp),
                ZoneId.systemDefault()
        ).format(FORMATTER);
    }

    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);

        int startY = 60;
        int rowHeight = 65;
        int spacing = 8;

        int left = width / 2 - 200;
        int right = width / 2 + 200;

        for (int i = 0; i < plannedEvents.size(); i++) {
            CalendarClientCache.CalendarEventData event = plannedEvents.get(i);

            int y = startY + i * (rowHeight + spacing);

            boolean selected = event.id().equals(selectedEventId);

            int backgroundColor = selected ? 0xFF354D68 : 0xFF252525;

            graphics.fill(left, y, right, y + rowHeight, backgroundColor);

            graphics.text(
                    this.font,
                    Component.literal(event.eventType().toString()),
                    left + 10,
                    y + 8,
                    0xFFFFFFFF
            );

            graphics.text(
                    this.font,
                    Component.translatable(
                            "gui.teamwar.calendar.cancel.start",
                            formatTime(event.startTime())
                    ),
                    left + 10,
                    y + 25,
                    0xFFCCCCCC
            );

            graphics.text(
                    this.font,
                    Component.translatable(
                            "gui.teamwar.calendar.cancel.end",
                            formatTime(event.endTime())
                    ),
                    left + 10,
                    y + 42,
                    0xFFCCCCCC
            );
        }
    }
}