$(document).ready(function(){
    $('select').hide();

    $('input[name="semester"]').on('change', function(){
        $('select').hide().prop('disabled', true);

        if ($(this).val() == 's1') {
            $('#s1').show().prop('disabled', false);
        }

        else if ($(this).val() == 's2') {
            $('#s2').show().prop('disabled', false);
        }
    });
});