package logisticspipes.network.packets.gui;

import logisticspipes.network.LPDataInputStream;
import logisticspipes.network.LPDataOutputStream;
import logisticspipes.network.abstractpackets.ModernPacket;
import logisticspipes.utils.gui.ColorSlot;
import logisticspipes.utils.gui.DummyContainer;
import logisticspipes.utils.gui.DummySlot;
import logisticspipes.utils.gui.FluidSlot;
import logisticspipes.utils.item.ItemIdentifierStack;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import java.io.IOException;

@Accessors(chain = true)
public class DummyContainerSlotShift extends ModernPacket {

    @Getter
    @Setter
    int slotId;

    @Getter
    @Setter
    int newValue;

    public DummyContainerSlotShift(int id) {
        super(id);
    }

    @Override
    public void readData(LPDataInputStream data) throws IOException {
        slotId = data.readInt();
        newValue = data.readInt();
    }

    @Override
    public void processPacket(EntityPlayer player) {
        if (!(player instanceof EntityPlayerMP) || !(player.openContainer instanceof DummyContainer container)) {
            return;
        }

        if (slotId < 0 || slotId >= container.inventorySlots.size()) {
            return;
        }

        Slot slot = container.inventorySlots.get(slotId);
        if (!(slot instanceof DummySlot) && !(slot instanceof ColorSlot) && !(slot instanceof FluidSlot)) {
            return;
        }

        var stack = slot.getStack();
        if (stack == null) return;

        stack = stack.copy();

        newValue = Math.min(newValue, slot.inventory.getInventoryStackLimit());
        newValue = Math.max(newValue, 1);

        stack.stackSize = newValue;

        slot.putStack(stack);
    }

    @Override
    public void writeData(LPDataOutputStream data) throws IOException {
        data.writeInt(slotId);
        data.writeInt(newValue);
    }

    @Override
    public ModernPacket template() {
        return new DummyContainerSlotShift(getId());
    }
}
