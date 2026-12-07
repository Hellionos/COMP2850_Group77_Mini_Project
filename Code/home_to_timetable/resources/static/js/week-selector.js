$(document).ready(function(){
    $('#s1, #s2').hide();

    $('input[name="semester"]').on('change', function(){
        $('#s1, #s2').hide().prop('disabled', true);

        if ($(this).val() == 's1') {
            $('#s1').show().prop('disabled', false);
        }

        else if ($(this).val() == 's2') {
            $('#s2').show().prop('disabled', false);
        }
    });
});