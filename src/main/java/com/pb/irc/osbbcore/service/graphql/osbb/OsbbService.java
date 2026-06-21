package com.pb.irc.osbbcore.service.graphql.osbb;

import com.netflix.dgs.codegen.generated.types.CreateOsbbManualInput;
import com.netflix.dgs.codegen.generated.types.Osbb;

import java.util.List;

public interface OsbbService {
    List<Osbb> getOsbbList();
    Osbb getOsbbDetails(String id);
    Osbb createOsbbManual(CreateOsbbManualInput input);
}
