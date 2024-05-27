package com.zb.kl.busi.twinArrange.vo.assistance;

import com.zb.kl.kldtcommons.metadata.FieldDefinition;
import lombok.Data;

import java.util.List;

/**
 *
 *
 *
 * @author gxc
 * @since 2024-02-01
 */
@Data
public class FunctionDocument {

  private String name;

  private String description;

  private List<FieldDefinition> parameters;

  private FieldDefinition result;

}
