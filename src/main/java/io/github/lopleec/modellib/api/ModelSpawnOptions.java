package io.github.lopleec.modellib.api;

import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.joml.Vector3f;

public final class ModelSpawnOptions {

    private final ItemDisplay.ItemDisplayTransform itemDisplayTransform;
    private final Display.Billboard billboard;
    private final Vector3f translation;
    private final Vector3f scale;
    private final Vector3f rotation;
    private final Float viewRange;
    private final Float displayWidth;
    private final Float displayHeight;
    private final Float shadowRadius;
    private final Float shadowStrength;
    private final Boolean persistent;
    private final Boolean gravity;

    private ModelSpawnOptions(Builder builder) {
        this.itemDisplayTransform = builder.itemDisplayTransform;
        this.billboard = builder.billboard;
        this.translation = builder.translation == null ? null : new Vector3f(builder.translation);
        this.scale = builder.scale == null ? null : new Vector3f(builder.scale);
        this.rotation = builder.rotation == null ? null : new Vector3f(builder.rotation);
        this.viewRange = builder.viewRange;
        this.displayWidth = builder.displayWidth;
        this.displayHeight = builder.displayHeight;
        this.shadowRadius = builder.shadowRadius;
        this.shadowStrength = builder.shadowStrength;
        this.persistent = builder.persistent;
        this.gravity = builder.gravity;
    }

    public static Builder builder() {
        return new Builder();
    }

    public ItemDisplay.ItemDisplayTransform itemDisplayTransform() {
        return this.itemDisplayTransform;
    }

    public Display.Billboard billboard() {
        return this.billboard;
    }

    public Vector3f translation() {
        return this.translation == null ? null : new Vector3f(this.translation);
    }

    public Vector3f scale() {
        return this.scale == null ? null : new Vector3f(this.scale);
    }

    public Vector3f rotation() {
        return this.rotation == null ? null : new Vector3f(this.rotation);
    }

    public Float viewRange() {
        return this.viewRange;
    }

    public Float displayWidth() {
        return this.displayWidth;
    }

    public Float displayHeight() {
        return this.displayHeight;
    }

    public Float shadowRadius() {
        return this.shadowRadius;
    }

    public Float shadowStrength() {
        return this.shadowStrength;
    }

    public Boolean persistent() {
        return this.persistent;
    }

    public Boolean gravity() {
        return this.gravity;
    }

    public static final class Builder {

        private ItemDisplay.ItemDisplayTransform itemDisplayTransform;
        private Display.Billboard billboard;
        private Vector3f translation;
        private Vector3f scale;
        private Vector3f rotation;
        private Float viewRange;
        private Float displayWidth;
        private Float displayHeight;
        private Float shadowRadius;
        private Float shadowStrength;
        private Boolean persistent;
        private Boolean gravity;

        private Builder() {
        }

        public Builder itemDisplayTransform(ItemDisplay.ItemDisplayTransform value) {
            this.itemDisplayTransform = value;
            return this;
        }

        public Builder billboard(Display.Billboard value) {
            this.billboard = value;
            return this;
        }

        public Builder translation(Vector3f value) {
            this.translation = value == null ? null : new Vector3f(value);
            return this;
        }

        public Builder scale(Vector3f value) {
            this.scale = value == null ? null : new Vector3f(value);
            return this;
        }

        public Builder rotation(Vector3f value) {
            this.rotation = value == null ? null : new Vector3f(value);
            return this;
        }

        public Builder viewRange(float value) {
            this.viewRange = value;
            return this;
        }

        public Builder displayWidth(float value) {
            this.displayWidth = value;
            return this;
        }

        public Builder displayHeight(float value) {
            this.displayHeight = value;
            return this;
        }

        public Builder shadowRadius(float value) {
            this.shadowRadius = value;
            return this;
        }

        public Builder shadowStrength(float value) {
            this.shadowStrength = value;
            return this;
        }

        public Builder persistent(boolean value) {
            this.persistent = value;
            return this;
        }

        public Builder gravity(boolean value) {
            this.gravity = value;
            return this;
        }

        public ModelSpawnOptions build() {
            return new ModelSpawnOptions(this);
        }
    }
}
