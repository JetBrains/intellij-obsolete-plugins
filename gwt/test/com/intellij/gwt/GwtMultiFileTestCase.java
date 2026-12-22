package com.intellij.gwt;

import com.intellij.openapi.projectRoots.Sdk;
import com.intellij.refactoring.MultiFileTestCase;
import org.jetbrains.annotations.NotNull;

public abstract class GwtMultiFileTestCase extends MultiFileTestCase {

  @Override
  protected Sdk getTestProjectJdk() {
    return GwtTestCase.createTestJdk();
  }

  @NotNull
  @Override
  protected String getTestDataPath() {
    return GwtTestCase.getGwtTestDataPath();
  }
}
