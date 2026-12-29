// The dropdown is attached to the body, out of reach of the CSS rules based on the invalid field
$(document).on('select2:open', ({ target }) => {
  $(target).data('select2').$dropdown
    .toggleClass('is-invalid', target.classList.contains('is-invalid'));
});
