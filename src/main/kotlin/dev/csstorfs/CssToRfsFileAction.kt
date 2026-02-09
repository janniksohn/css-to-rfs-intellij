package dev.csstorfs

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.fileEditor.FileDocumentManager
import com.intellij.openapi.vfs.VirtualFile

class CssToRfsFileAction : AnAction() {

    companion object {
        private val SUPPORTED_EXTENSIONS = setOf("css", "scss")
    }

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val virtualFiles = e.getData(CommonDataKeys.VIRTUAL_FILE_ARRAY) ?: return
        val settings = CssToRfsSettings.getInstance()
        val effectiveProperties = settings.getEffectiveProperties()

        WriteCommandAction.runWriteCommandAction(project, "Convert CSS to RFS", null, Runnable {
            for (file in virtualFiles) {
                if (!isSupportedFile(file)) continue
                val document = FileDocumentManager.getInstance().getDocument(file) ?: continue
                val text = document.text
                val lines = text.split("\n")

                val converted = lines.joinToString("\n") { line ->
                    RfsConverter.cssToRfsSkippingExisting(line, effectiveProperties)
                }

                if (converted != text) {
                    document.setText(converted)
                }
            }
        })
    }

    override fun update(e: AnActionEvent) {
        val files = e.getData(CommonDataKeys.VIRTUAL_FILE_ARRAY)
        e.presentation.isEnabledAndVisible = files?.any { isSupportedFile(it) } == true
    }

    private fun isSupportedFile(file: VirtualFile): Boolean {
        return !file.isDirectory && file.extension?.lowercase() in SUPPORTED_EXTENSIONS
    }
}
