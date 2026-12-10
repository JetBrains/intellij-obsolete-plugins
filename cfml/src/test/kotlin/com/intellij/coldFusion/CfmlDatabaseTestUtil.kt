// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.coldFusion

import com.intellij.concurrency.resetThreadContext
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.ModalityState
import com.intellij.openapi.application.WriteAction
import com.intellij.openapi.application.impl.TestOnlyThreading
import com.intellij.openapi.progress.EmptyProgressIndicator
import com.intellij.openapi.progress.ProgressIndicatorProvider
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.sql.dialects.SqlLanguageDialect
import com.intellij.sql.dialects.setDialectMappingSync
import com.intellij.testFramework.IndexingTestUtil
import java.awt.Toolkit

/**
 * Copies of the `DatabaseTestUtils` helpers. The Database test framework is not published for external plugins.
 */
internal object CfmlDatabaseTestUtil {
  fun setDialectMapping(project: Project, file: VirtualFile?, dialect: SqlLanguageDialect?) {
    WriteAction.runAndWait<RuntimeException> { project.setDialectMappingSync(file, dialect) }
    IndexingTestUtil.waitUntilIndexesAreReady(project)
  }

  fun invokeOnPooledThreadSync(runnable: () -> Unit) {
    val application = ApplicationManager.getApplication()
    if (!application.isDispatchThread) {
      runnable()
      return
    }
    val loop = Toolkit.getDefaultToolkit().systemEventQueue.createSecondaryLoop()
    var error: Throwable? = null
    val indicator = ProgressIndicatorProvider.getGlobalProgressIndicator() ?: EmptyProgressIndicator()
    application.executeOnPooledThread {
      ProgressManager.getInstance().executeProcessUnderProgress({
        try {
          runnable()
        }
        catch (e: Throwable) {
          error = e
        }
        finally {
          application.invokeLater({ loop.exit() }, ModalityState.any())
        }
      }, indicator)
    }
    resetThreadContext {
      TestOnlyThreading.releaseTheAcquiredWriteIntentLockThenExecuteActionAndTakeWriteIntentLockBack { loop.enter() }
    }
    error?.let { throw it }
  }
}
