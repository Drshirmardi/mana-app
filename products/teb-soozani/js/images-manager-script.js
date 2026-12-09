let formData;
let selectedId = null;
let tempFiles = ["", "", ""];
let updateImagesUrl = ["", "", ""];

function saveTreatment() {
    let title = $('#edtTitle').val();

    $('input:file').each(function (i, obj) {
        if (this.files.length !== 0) {
            formData.append('file_' + i, obj.files[0]);
        }

    });

    $('#progressContainer').css('display', 'block');
    $.ajax({
        url: '../treatment/uploadImages',
        data: formData,
        contentType: false,
        processData: false,
        type: 'post',
        cache: false,
        xhr: function () {
            let myXhr = $.ajaxSettings.xhr();
            if (myXhr.upload) {
                myXhr.upload.addEventListener('progress', progress, false);
            }
            return myXhr;
        },
        success: function (data) {
            $('#progress').css('background-color', '#388E3C');
            //for save new item
            if (updateImagesUrl[0] === "" && updateImagesUrl[1] === "" && updateImagesUrl[2] === "") {
                let postData = {
                    'title': title,
                    'imageUrls': data
                };

                $.ajax({
                    url: '../treatment/saveNew',
                    data: {
                        'data': postData
                    },
                    type: 'post',
                    success: function (response) {
                        $('#progress').css('background-color', 'darkslateblue');
                        $('#progressContainer').css('display', 'none');
                        if (response === '1') {
                            alert("عملیات با موفقیت انجام شد");
                            location.reload();
                        } else
                            alert("خطایی رخ داده \n" + response);
                    },
                    fail: function (error) {
                        $('#progress').css('background-color', 'darkslateblue');
                        $('#progressContainer').css('display', 'none');

                    }
                });
            } else { //for update exciting item
                data = JSON.parse(data);

                let dataPos = 0;
                for (let i = 0; i < tempFiles.length; i++) {
                    if (tempFiles[i] !== "") {
                        tempFiles[i] = data[dataPos];
                        dataPos++;
                    }
                }

                updateImagesUrl = JSON.parse(updateImagesUrl);
                for (let i = 0; i < tempFiles.length; i++) {
                    if (tempFiles[i] !== "")
                        updateImagesUrl[i] = tempFiles[i]
                }

                let postData = {
                    "id": selectedId,
                    "title": title,
                    "imageUrls": JSON.stringify(updateImagesUrl)
                };

                $.ajax({
                    url: '../treatment/update',
                    data: {
                        'data': postData
                    },
                    type: 'post',
                    success: function (response) {
                        $('#progress').css('background-color', 'darkslateblue');
                        $('#progressContainer').css('display', 'none');
                        if (response === '1') {
                            alert("عملیات با موفقیت انجام شد");
                            location.reload();
                        } else
                            alert("خطایی رخ داده \n" + response);
                    },
                    fail: function (error) {
                        $('#progress').css('background-color', 'darkslateblue');
                        $('#progressContainer').css('display', 'none');
                    }
                });
            }
        },
        fail: function (error) {
            alert(error);
        }
    });

    function progress(e) {
        if (e.lengthComputable) {
            let max = e.total;
            let current = e.loaded;
            let percentage = (current * 100) / max;

            $('#progress').css('width', percentage + '%').attr('aria-valuenow', percentage)
        }
    }

}

function showTreatment(i, id, urls) {
    let imgUrl1 = $('#imgTreatment' + i + '-1').attr('src');
    let imgUrl2 = $('#imgTreatment' + i + '-2').attr('src');
    let imgUrl3 = $('#imgTreatment' + i + '-3').attr('src');
    let title = $('#lblTreatment' + i).text();

    $('#img1').css('background-image', 'url(' + encodeURI(imgUrl1) + ')');
    $('#img2').css('background-image', 'url(' + encodeURI(imgUrl2) + ')');
    $('#img3').css('background-image', 'url(' + encodeURI(imgUrl3) + ')');
    $('#edtTitle').val(title);

    selectedId = id;
    updateImagesUrl = urls;
}

function previewImage(which) {
    let fReader = new FileReader();
    formData = new FormData();
    let file = document.getElementById("file" + which).files[0];
    fReader.readAsDataURL(file);
    fReader.onload = function (ofEvent) {
        document.getElementById("img" + which).style.display = "inline-block";
        document.getElementById("img" + which).style.backgroundImage = "url(" + ofEvent.target.result + ")";
    };

    tempFiles[which - 1] = file;
}