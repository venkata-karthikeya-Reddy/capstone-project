(function($, $document) {
    "use strict";

    $document.on("dialog-ready", function() {
        var $dropdown = $("[name='./chevronStyle']");
        if (!$dropdown.val()) {
            $dropdown.val("double-black").trigger("change");
        }
    });

})(Granite.$, jQuery(document));
