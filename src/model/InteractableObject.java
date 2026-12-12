
package model;

import java.awt.Rectangle;

// Dibantu AI untuk menerapkan hierarki objek permainan dan kontrak collision.
public class InteractableObject extends GameObject implements Collidable {

    public enum ObjectType {
        NOTE,
        DOOR,
        ITEM,
        FURNITURE
    }

    private String name;
    private String description;
    private Rectangle bounds;
    private ObjectType type;
    private boolean inspected;

    public InteractableObject(
            String name,
            String description,
            int x,
            int y,
            int width,
            int height,
            ObjectType type) {

        this.name = name;
        this.description = description;

        this.bounds = new Rectangle(
            x, y, width, height
        );

        this.type = type;
        this.inspected = false;
    }

    // Memeriksa jarak karakter dengan objek
    public boolean isNear(Rectangle playerBounds) {

        Rectangle interactionArea = new Rectangle(bounds);

        interactionArea.grow(35, 35);

        return interactionArea.intersects(playerBounds);
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public Rectangle getBounds() {
        return new Rectangle(bounds);
    }

    public ObjectType getType() {
        return type;
    }

    public boolean isInspected() {
        return inspected;
    }

    public void inspect() {
        inspected = true;
    }

    /** Memulihkan status objek dari data save. */
    public void setInspected(boolean inspected) {
        this.inspected = inspected;
    }

    public String getPrompt() {
        return "[E] Periksa " + name;
    }
}
