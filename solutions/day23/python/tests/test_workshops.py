def test_lists_every_workshop_that_builds_a_toy_with_its_free_slots(post_office):
    assert post_office.post("workshop", "can-build", "drone") == 0

    assert "gadgets-north   0 free slots" in post_office.out
    assert "toys-west       4 free slots" in post_office.out


def test_says_so_when_nobody_builds_it(post_office):
    assert post_office.post("workshop", "can-build", "real", "dragon") == 3
