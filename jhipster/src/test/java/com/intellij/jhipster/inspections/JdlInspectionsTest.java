// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.

package com.intellij.jhipster.inspections;

import com.intellij.codeInspection.LocalInspectionTool;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;

import java.util.List;

public class JdlInspectionsTest extends BasePlatformTestCase {
  @Override
  protected String getTestDataPath() {
    return "src/test/testData/inspections";
  }

  public void testUnusedEntities() {
    doTest(JdlUnusedDeclarationInspection.class, "UnusedEntities.jdl");
  }

  public void testUnusedEnums() {
    doTest(JdlUnusedDeclarationInspection.class, "UnusedEnums.jdl");
  }

  public void testDuplicatedEntity() {
    doTest(JdlDuplicatedDeclarationInspection.class, "DuplicatedEntity.jdl");
  }

  public void testDuplicatedEnum() {
    doTest(JdlDuplicatedDeclarationInspection.class, "DuplicatedEnum.jdl");
  }

  public void testUnknownOption() {
    doTest(JdlUnknownOptionInspection.class, "UnknownOptions.jdl");
  }

  public void testIncorrectOptionType() {
    doTest(JdlIncorrectOptionTypeInspection.class, "IncorrectOptionTypes.jdl");
  }

  private void doTest(Class<? extends LocalInspectionTool> inspection, String file) {
    myFixture.enableInspections(List.of(inspection));
    myFixture.configureByFile(file);
    myFixture.checkHighlighting();
  }
}
