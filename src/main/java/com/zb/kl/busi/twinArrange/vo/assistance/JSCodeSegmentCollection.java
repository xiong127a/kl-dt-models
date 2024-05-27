package com.zb.kl.busi.twinArrange.vo.assistance;

import lombok.Data;

import java.util.List;

/**
 *
 * @author gxc
 * @since 2024-02-01
 */

@Data
public class JSCodeSegmentCollection {
  
  private String version;

  private List<JSCodeSegments> segments;
}
