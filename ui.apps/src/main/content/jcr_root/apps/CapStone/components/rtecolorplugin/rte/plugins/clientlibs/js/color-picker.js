// RTE ColorPicker Plugin code (patched to remove lodash/underscore)
(function ($, CUI) {
    var GROUP = "colorformat",
        COLOR_PICKER_FEATURE = "colorPicker",
        DIALOG = "colorPickerDialog",
        PICKER_NAME_IN_POPOVER = "color",
        REQUESTER = "requester",
        TITLE = "Color Picker",
        ICON = "textColor",
        PICKER_URL = "/apps/CapStone/components/rtecolorplugin/rte/plugins/popovers/color-picker/cq:dialog.html";

    // native helpers
    function isEmpty(v) {
        if (v === undefined || v === null) return true;
        if (typeof v === "string") return v.trim().length === 0;
        if (Array.isArray(v)) return v.length === 0;
        if (typeof v === "object") return Object.keys(v).length === 0;
        return false;
    }
    function isUndefined(v) { return typeof v === "undefined"; }
    function defer(fn) { return setTimeout(fn, 0); }

    addPluginToDefaultUISettings();
    if (document.location.pathname.indexOf("/editor.html/") > -1) {
        addDialogTemplate();
    }

    var ColorPickerDialog = new Class({
        extend: CUI.rte.ui.cui.AbstractDialog,
        toString: "ColorPickerDialog",
        initialize: function (config) { this.exec = config.execute; },
        getDataType: function () { return DIALOG; }
    });

    var ColorPickerPlugin = new Class({
        toString: "ColorPickerPlugin",
        extend: CUI.rte.plugins.Plugin,
        pickerUI: null,

        getFeatures: function () { return [COLOR_PICKER_FEATURE]; },

        initializeUI: function (tbGenerator) {
            var plg = CUI.rte.plugins;
            if (!this.isFeatureEnabled(COLOR_PICKER_FEATURE)) return;

            this.pickerUI = tbGenerator.createElement(COLOR_PICKER_FEATURE, this, false, { title: TITLE });
            tbGenerator.addElement(GROUP, plg.Plugin.SORT_FORMAT, this.pickerUI, 10);

            var groupFeature = GROUP + "#" + COLOR_PICKER_FEATURE;
            tbGenerator.registerIcon(groupFeature, ICON);
        },

        execute: function (id, value, envOptions) {
            if (!isValidSelection()) return;

            var context = envOptions.editContext,
                selection = CUI.rte.Selection.createProcessingSelection(context),
                ek = this.editorKernel,
                startNode = selection.startNode;

            if ((selection.startOffset === startNode.length) && (startNode != selection.endNode)) {
                startNode = startNode.nextSibling;
            }

            var tag = CUI.rte.Common.getTagInPath(context, startNode, "span"),
                plugin = this,
                dialog,
                color = $(tag).css("color"),
                dm = ek.getDialogManager(),
                $container = CUI.rte.UIUtils.getUIContainer($(context.root)),
                propConfig = { 'parameters': { 'command': this.pluginId + '#' + COLOR_PICKER_FEATURE } };

            if (this.ColorPickerDialog) {
                dialog = this.ColorPickerDialog;
            } else {
                dialog = new ColorPickerDialog();
                dialog.attach(propConfig, $container, this.editorKernel);
                dialog.$dialog.css("-webkit-transform", "scale(0.9)").css("-webkit-transform-origin", "0 0")
                    .css("-moz-transform", "scale(0.9)").css("-moz-transform-origin", "0px 0px");
                dialog.$dialog.find("iframe").attr("src", getPickerIFrameUrl(color));
                this.ColorPickerDialog = dialog;
            }

            dm.show(dialog);
            registerReceiveDataListener(receiveMessage);

            function isValidSelection() {
                var winSel = window.getSelection();
                return winSel && winSel.rangeCount === 1 && winSel.getRangeAt(0).toString().length > 0;
            }

            function getPickerIFrameUrl(color) {
                var url = PICKER_URL + "?" + REQUESTER + "=" + GROUP;
                if (!isEmpty(color)) url = url + "&" + PICKER_NAME_IN_POPOVER + "=" + encodeURIComponent(color);
                return url;
            }

            function removeReceiveDataListener(handler) {
                if (window.removeEventListener) window.removeEventListener("message", handler);
                else if (window.detachEvent) window.detachEvent("onmessage", handler);
            }

            function registerReceiveDataListener(handler) {
                if (window.addEventListener) window.addEventListener("message", handler, false);
                else if (window.attachEvent) window.attachEvent("onmessage", handler);
            }

            function receiveMessage(event) {
                if (!event || isEmpty(event.data)) return;

                var message;
                try {
                    if (typeof event.data === "string") message = JSON.parse(event.data);
                    else message = event.data;
                } catch (e) { return; }

                if (!message || message.sender !== GROUP) return;

                var action = message.action;
                if (action === "submit") {
                    if (!isEmpty(message.data)) ek.relayCmd(id, message.data);
                    plugin.AEMLabStyleSelectDialog = null;
                } else if (action === "remove") {
                    ek.relayCmd(id);
                    plugin.ColorPickerDialog = null;
                } else if (action === "cancel") {
                    plugin.ColorPickerDialog = null;
                }

                dialog.hide();
                removeReceiveDataListener(receiveMessage);
            }
        },

        updateState: function (selDef) {
            var hasUC = this.editorKernel.queryState(COLOR_PICKER_FEATURE, selDef);
            if (this.pickerUI != null) this.pickerUI.setSelected(hasUC);
        }
    });

    CUI.rte.plugins.PluginRegistry.register(GROUP, ColorPickerPlugin);

    function addPluginToDefaultUISettings() {
        var toolbar = CUI.rte.ui.cui.DEFAULT_UI_SETTINGS.fullscreen.toolbar;
        toolbar.splice(3, 0, GROUP + "#" + COLOR_PICKER_FEATURE);
    }

    var ColorPickerCmd = new Class({
        toString: "ColorPickerCmd",
        extend: CUI.rte.commands.Command,
        isCommand: function (cmdStr) { return (cmdStr.toLowerCase() == COLOR_PICKER_FEATURE); },
        getProcessingOptions: function () {
            var cmd = CUI.rte.commands.Command;
            return cmd.PO_SELECTION | cmd.PO_BOOKMARK | cmd.PO_NODELIST;
        },
        _getTagObject: function (color) {
            return { "tag": "span", "attributes": { "style": "color: " + color } };
        },
        execute: function (execDef) {
            var color = execDef.value ? execDef.value[PICKER_NAME_IN_POPOVER] : undefined,
                selection = execDef.selection,
                nodeList = execDef.nodeList;
            if (!selection || !nodeList) return;

            var common = CUI.rte.Common, context = execDef.editContext, tagObj = this._getTagObject(color);

            if (isEmpty(color)) {
                nodeList.removeNodesByTag(execDef.editContext, tagObj.tag, undefined, true);
                return;
            }

            var tags = common.getTagInPath(context, selection.startNode, tagObj.tag);
            if (tags != null) {
                nodeList.removeNodesByTag(execDef.editContext, tagObj.tag, undefined, true);
                nodeList.commonAncestor = nodeList.nodes[0].dom.parentNode;
            }
            nodeList.surround(execDef.editContext, tagObj.tag, tagObj.attributes);
        }
    });

    CUI.rte.commands.CommandRegistry.register(COLOR_PICKER_FEATURE, ColorPickerCmd);

    function addDialogTemplate() {
        var url = PICKER_URL + "?" + REQUESTER + "=" + GROUP;
        var html = "<iframe width='500px' height='300px' frameBorder='0' src='" + url + "'></iframe>";
        if (isUndefined(CUI.rte.Templates)) CUI.rte.Templates = {};
        if (isUndefined(CUI.rte.templates)) CUI.rte.templates = {};
        CUI.rte.templates['dlg-' + DIALOG] = CUI.rte.Templates['dlg-' + DIALOG] = Handlebars.compile(html);
    }
}(jQuery, window.CUI, jQuery(document)));


// RTE ColorPicker Popover code (inside iframe)
(function ($, $document) {
    var SENDER = "colorformat",
        REQUESTER = "requester",
        COLOR = "color",
        ADD_COLOR_BUT = "#CP_ADD_COLOR",
        REMOVE_COLOR_BUT = "#CP_REMOVE_COLOR",
        DIALOG_CLASS = "color-Picker-Dialog";

    function isEmpty(v) {
        if (v === undefined || v === null) return true;
        if (typeof v === "string") return v.trim().length === 0;
        if (Array.isArray(v)) return v.length === 0;
        if (typeof v === "object") return Object.keys(v).length === 0;
        return false;
    }
    function defer(fn) { return setTimeout(fn, 0); }

    function queryParameters() {
        var result = {};
        var query = window.location.search ? window.location.search.substring(1) : "";
        if (!query) return result;
        query.split("&").forEach(function (pair) {
            if (!pair) return;
            var param = pair.split("=");
            var key = decodeURIComponent(param[0]);
            var value = param[1] ? decodeURIComponent(param[1]) : "";
            result[key] = value;
        });
        return result;
    }

    if (queryParameters()[REQUESTER] !== SENDER) return;

    $(function () { defer(setupPopoverIframe); });

    function setupPopoverIframe() {
        var queryParams = queryParameters(),
            $dialog = $("coral-dialog.cq-Dialog");

        $dialog.addClass(DIALOG_CLASS);
        if ($dialog.length === 0) return;

        try { $dialog[0].open = true; } catch (e) {}

        var $addColor = $dialog.find(ADD_COLOR_BUT),
            $removeColor = $dialog.find(REMOVE_COLOR_BUT),
            color = queryParams[COLOR],
            $colorPicker = $dialog.find("[name='./" + COLOR + "']");

        if (!isEmpty(color)) {
            color = decodeURIComponent(color);
            if (color.indexOf("rgb") == 0 && window.CUI && CUI.util && CUI.util.color && typeof CUI.util.color.RGBAToHex === "function") {
                color = CUI.util.color.RGBAToHex(color);
            }
            $colorPicker.val(color);
        }

        adjustHeader($dialog);
        $addColor.off('click.colorPicker').on('click.colorPicker', sendDataMessage);
        $removeColor.off('click.colorPicker').on('click.colorPicker', sendRemoveMessage);
    }

    function adjustHeader($dialog) {
        var $header = $dialog.find(".coral-Dialog-header");
        if ($header.length === 0) $header = $dialog.find(".coral3-Dialog-header");
        $header.find(".cq-dialog-submit").remove();
        $header.find(".cq-dialog-cancel").click(function (event) {
            event.preventDefault();
            $dialog.remove();
            sendCancelMessage();
        });
    }

    function sendCancelMessage() {
        var message = { sender: SENDER, action: "cancel" };
        parent.postMessage(JSON.stringify(message), "*");
    }
    function sendRemoveMessage() {
        var message = { sender: SENDER, action: "remove" };
        parent.postMessage(JSON.stringify(message), "*");
    }
    function sendDataMessage() {
        var message = { sender: SENDER, action: "submit", data: {} },
            $dialog = $("." + DIALOG_CLASS),
            color = $dialog.find("[name='./" + COLOR + "']").val();
        if (color && color.indexOf("rgb") >= 0 && window.CUI && CUI.util && CUI.util.color && typeof CUI.util.color.RGBAToHex === "function") {
            color = CUI.util.color.RGBAToHex(color);
        }
        message.data[COLOR] = color;
        parent.postMessage(JSON.stringify(message), "*");
    }
})(jQuery, jQuery(document));
