package com.zb.kl.busi.twinArrange.assistance;

import lombok.Data;

import java.util.List;

/**
 *
 * @author demo2
 * @since 2020-05-22
 */

@Data
public class JSCodeSegmentCollection {
  
  private String version;

  private List<JSCodeSegments> segments;
}
