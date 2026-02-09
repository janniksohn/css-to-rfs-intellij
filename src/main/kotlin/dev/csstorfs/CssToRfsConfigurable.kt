package dev.csstorfs

import com.intellij.openapi.options.Configurable
import com.intellij.openapi.ui.Messages
import com.intellij.ui.ToolbarDecorator
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBList
import com.intellij.ui.components.JBScrollPane
import com.intellij.util.ui.FormBuilder
import com.intellij.util.ui.JBUI
import java.awt.BorderLayout
import java.awt.Dimension
import javax.swing.*

class CssToRfsConfigurable : Configurable {

    private var mainPanel: JPanel? = null
    private lateinit var additionalModel: DefaultListModel<String>
    private lateinit var excludedModel: DefaultListModel<String>

    override fun getDisplayName(): String = "CSS to RFS"

    override fun createComponent(): JComponent {
        val settings = CssToRfsSettings.getInstance()

        // Default properties display (read-only)
        val defaultPropsText = CssToRfsSettings.DEFAULT_PROPERTIES.joinToString(", ")
        val defaultLabel = JBLabel("<html><body style='width: 400px'>$defaultPropsText</body></html>")
        defaultLabel.border = JBUI.Borders.empty(4)

        // Additional properties list
        additionalModel = DefaultListModel<String>()
        settings.additionalProperties.forEach { additionalModel.addElement(it) }
        val additionalList = JBList(additionalModel)
        additionalList.emptyText.text = "No additional properties"
        val additionalToolbar = ToolbarDecorator.createDecorator(additionalList)
            .setAddAction {
                val value = promptForProperty("Add Additional Property", "Enter CSS property name:")
                if (value != null) {
                    additionalModel.addElement(value.trim().lowercase())
                }
            }
            .setRemoveAction {
                val selected = additionalList.selectedIndices
                for (i in selected.reversed()) {
                    additionalModel.remove(i)
                }
            }
            .disableUpDownActions()
            .createPanel()
        additionalToolbar.preferredSize = Dimension(450, 120)

        // Excluded properties list
        excludedModel = DefaultListModel<String>()
        settings.excludedProperties.forEach { excludedModel.addElement(it) }
        val excludedList = JBList(excludedModel)
        excludedList.emptyText.text = "No excluded properties"
        val excludedToolbar = ToolbarDecorator.createDecorator(excludedList)
            .setAddAction {
                val value = promptForProperty("Exclude Property", "Enter CSS property name to exclude from defaults:")
                if (value != null) {
                    excludedModel.addElement(value.trim().lowercase())
                }
            }
            .setRemoveAction {
                val selected = excludedList.selectedIndices
                for (i in selected.reversed()) {
                    excludedModel.remove(i)
                }
            }
            .disableUpDownActions()
            .createPanel()
        excludedToolbar.preferredSize = Dimension(450, 120)

        // Effective properties display (read-only, computed)
        val effectivePanel = JPanel(BorderLayout())
        val effectiveLabel = JBLabel("")
        effectiveLabel.border = JBUI.Borders.empty(4)
        val effectiveScroll = JBScrollPane(effectiveLabel)
        effectiveScroll.preferredSize = Dimension(450, 60)
        effectivePanel.add(effectiveScroll, BorderLayout.CENTER)

        mainPanel = FormBuilder.createFormBuilder()
            .addLabeledComponent(
                JBLabel("Default properties (built-in):"),
                JBScrollPane(defaultLabel).apply { preferredSize = Dimension(450, 80) },
                1,
                true
            )
            .addSeparator()
            .addLabeledComponent(JBLabel("Additional properties:"), additionalToolbar, 1, true)
            .addSeparator()
            .addLabeledComponent(JBLabel("Excluded properties:"), excludedToolbar, 1, true)
            .addComponentFillVertically(JPanel(), 0)
            .panel

        return mainPanel!!
    }

    private fun promptForProperty(title: String, message: String): String? {
        return Messages.showInputDialog(message, title, null)
    }

    override fun isModified(): Boolean {
        val settings = CssToRfsSettings.getInstance()
        return getAdditionalFromModel() != settings.additionalProperties ||
                getExcludedFromModel() != settings.excludedProperties
    }

    override fun apply() {
        val settings = CssToRfsSettings.getInstance()
        settings.additionalProperties = getAdditionalFromModel()
        settings.excludedProperties = getExcludedFromModel()
    }

    override fun reset() {
        val settings = CssToRfsSettings.getInstance()
        additionalModel.clear()
        settings.additionalProperties.forEach { additionalModel.addElement(it) }
        excludedModel.clear()
        settings.excludedProperties.forEach { excludedModel.addElement(it) }
    }

    private fun getAdditionalFromModel(): List<String> {
        return (0 until additionalModel.size()).map { additionalModel[it] }
    }

    private fun getExcludedFromModel(): List<String> {
        return (0 until excludedModel.size()).map { excludedModel[it] }
    }
}
