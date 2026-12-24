def test_an_elf_at_the_desk_signs_the_dispatch(post_office):
    post_office.elf_at_the_desk("Pepper", "y")

    assert post_office.post("sign", "--child", "Noah Berg", "--town", "Frostby", "--gift", "skateboard") == 0

    signature = post_office.in_run("signatures/noah-berg-frostby.txt").read_text(encoding="utf-8")
    assert "gift=skateboard" in signature
    assert "elf=Pepper" in signature


def test_nobody_signs_without_a_person_at_a_terminal(post_office):
    assert post_office.post("sign", "--child", "Noah Berg", "--town", "Frostby", "--gift", "skateboard") == 4

    assert "an elf signs at a real desk" in post_office.err
    assert not post_office.in_run("signatures").exists()


def test_the_elf_can_say_no(post_office):
    post_office.elf_at_the_desk("Pepper", "n")

    assert post_office.post("sign", "--child", "Noah Berg", "--town", "Frostby", "--gift", "skateboard") == 4
