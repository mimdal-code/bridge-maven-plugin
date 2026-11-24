package com.github.mimdal.bridge.adapter;

import java.util.Map;

public interface NativeAdapter {

    String namespace();

    boolean supports(String goal);

    Map<String, Object> adapt(Map<String, Object> nativeConfiguration);
}