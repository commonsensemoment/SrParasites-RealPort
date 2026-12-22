package com.example.scapeandrunparasites.entity;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;

public interface IHitboxedEntity extends IEntityMultiPart {
   EntityParasiteBase getParent();
}
