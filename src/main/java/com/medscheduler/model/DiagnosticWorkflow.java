package com.medscheduler.model;

import java.io.Serializable;

public interface DiagnosticWorkflow extends Serializable {

    String getDiagnosticSummary();

    void recordDiagnostic(String data);

    String getDiagnosticFormTitle();
}
