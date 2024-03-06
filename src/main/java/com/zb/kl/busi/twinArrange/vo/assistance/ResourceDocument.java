package com.zb.kl.busi.twinArrange.vo.assistance;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.zb.kl.kldtcommons.metadata.BaseDefinition;
import com.zb.kl.kldtcommons.types.ModelType;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 *
 *
 * @author gxc
 * @since 2024-02-01
 */
@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class ResourceDocument extends BaseDefinition {


  @JsonIgnore
  private String className;

  @Override
  public ModelType getModelType() {
    return ModelType.Resource;
  }

}




