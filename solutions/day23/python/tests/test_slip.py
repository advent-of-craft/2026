from post_office.model import Child, Toy, Workshop
from post_office.slip import Slip


def slip_for(price):
    return Slip(Child("Mia Rossi", "Snowdale", 7, "nice"), Toy("sled", price, 3), Workshop("wood-shop", ["sled"], 1))


def test_forty_snow_coins_is_within_budget():
    assert slip_for(40).refusal() is None


def test_forty_one_snow_coins_is_over_budget():
    assert slip_for(41).refusal() is not None


def test_thirty_snow_coins_needs_no_signature():
    assert not slip_for(30).needs_a_signature


def test_thirty_one_snow_coins_needs_a_signature():
    assert slip_for(31).needs_a_signature
