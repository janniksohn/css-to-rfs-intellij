package dev.csstorfs

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.command.WriteCommandAction

class CssToRfsAction : AnAction() {

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun actionPerformed(e: AnActionEvent) {
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return
        val project = e.project ?: return
        val selectionModel = editor.selectionModel
        val selectedText = selectionModel.selectedText ?: return

        val settings = CssToRfsSettings.getInstance()
        val effectiveProperties = settings.getEffectiveProperties()

        val lines = selectedText.split("\n")
        val isRfs = RfsConverter.containsRfs(lines)

        val converted = lines.joinToString("\n") { line ->
            if (isRfs) RfsConverter.rfsToCss(line) else RfsConverter.cssToRfs(line, effectiveProperties)
        }

        WriteCommandAction.runWriteCommandAction(project) {
            editor.document.replaceString(
                selectionModel.selectionStart,
                selectionModel.selectionEnd,
                converted
            )
        }
    }

    override fun update(e: AnActionEvent) {
        val editor = e.getData(CommonDataKeys.EDITOR)
        e.presentation.isEnabled = editor?.selectionModel?.hasSelection() == true
    }
}
