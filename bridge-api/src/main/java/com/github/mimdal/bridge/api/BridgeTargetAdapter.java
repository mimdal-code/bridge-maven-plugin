package com.github.mimdal.bridge.api;

import com.github.mimdal.bridge.bridgefile.NativeYamlFile;

import java.util.Map;

public interface BridgeTargetAdapter {

    String namespace();

    boolean supports(String goal);

    Map<String, Object> adapt(Map<String, Object> nativeConfiguration);

    void validate(NativeYamlFile file);

    String describe(NativeYamlFile file);
}