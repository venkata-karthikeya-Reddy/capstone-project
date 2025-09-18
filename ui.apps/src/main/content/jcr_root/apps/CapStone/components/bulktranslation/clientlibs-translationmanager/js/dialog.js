(function (document, $) {
    "use strict";

    var CONTENT_TYPE = "./contentType",
        JOB_ACTION = "./jobAction",
        CREATE_NEW = "./createNewJob",
        ADD_EXISTING = "./addToExistingJob",
        PATHS = "./paths",
        PROJECT_ID = "./projectId";

    function toggleFields(dialog) {
        var contentType = dialog.find("[name='" + CONTENT_TYPE + "']").val(),
            jobAction = dialog.find("[name='" + JOB_ACTION + "']").val();

        var $paths = dialog.find("[name='" + PATHS + "']").closest(".coral-Form-fieldwrapper"),
            $jobAction = dialog.find("[name='" + JOB_ACTION + "']").closest(".coral-Form-fieldwrapper"),
            $createNew = dialog.find("[name='" + CREATE_NEW + "']").closest(".coral-Form-fieldwrapper"),
            $addExisting = dialog.find("[name='" + ADD_EXISTING + "']").closest(".coral-Form-fieldwrapper"),
            $projectId = dialog.find("[name='" + PROJECT_ID + "']").closest(".coral-Form-fieldwrapper");

        // Hide all by default
        $paths.hide();
        $jobAction.hide();
        $createNew.hide();
        $addExisting.hide();
        $projectId.hide();

        if (contentType === "Pages") {
            $paths.show();
            $jobAction.show();
            if (jobAction === "createNewJob") {
                $createNew.show();
                dialog.find("[name='" + CREATE_NEW + "']").attr("aria-required", "true");
            } else if (jobAction === "addToExistingJob") {
                $addExisting.show();
            }
        } else if (contentType === "Content Fragment") {
            $paths.show();
            $projectId.show();
        } else if (contentType === "Experience Fragment") {
            $paths.show();
            $jobAction.show();
            $projectId.show();
            if (jobAction === "createNewJob") {
                $createNew.show();
                dialog.find("[name='" + CREATE_NEW + "']").attr("aria-required", "true");
            } else if (jobAction === "addToExistingJob") {
                $addExisting.show();
            }
        }
    }

    $(document).on("dialog-ready", function (e) {
        var $dialog = $(e.target);
        toggleFields($dialog);

        $dialog.find("[name='" + CONTENT_TYPE + "']").on("change", function () {
            toggleFields($dialog);
        });

        $dialog.find("[name='" + JOB_ACTION + "']").on("change", function () {
            toggleFields($dialog);
        });
    });

})(document, Granite.$);
